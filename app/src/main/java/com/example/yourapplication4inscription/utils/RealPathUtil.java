package com.example.yourapplication4inscription.utils;

import android.content.ContentUris;
import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.DocumentsContract;
import android.provider.MediaStore;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;

/**
 * Utility class to convert URI to real file path
 * Handles different Android versions and storage providers
 */
public class RealPathUtil {
    
    /**
     * Get real file path from URI
     * @param context Application context
     * @param uri File URI
     * @return Real file path as String
     */
    public static String getRealPath(Context context, Uri uri) {
        String realPath = null;
        
        // Check if Android version is KitKat or above
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
            // Check if URI is a document URI
            if (DocumentsContract.isDocumentUri(context, uri)) {
                // External Storage Provider
                if (isExternalStorageDocument(uri)) {
                    final String docId = DocumentsContract.getDocumentId(uri);
                    final String[] split = docId.split(":");
                    final String type = split[0];
                    
                    if ("primary".equalsIgnoreCase(type)) {
                        realPath = Environment.getExternalStorageDirectory() + "/" + split[1];
                    }
                }
                // Downloads Provider
                else if (isDownloadsDocument(uri)) {
                    final String id = DocumentsContract.getDocumentId(uri);
                    final Uri contentUri = ContentUris.withAppendedId(
                            Uri.parse("content://downloads/public_downloads"), Long.parseLong(id));
                    realPath = getDataColumn(context, contentUri, null, null);
                }
                // Media Provider
                else if (isMediaDocument(uri)) {
                    final String docId = DocumentsContract.getDocumentId(uri);
                    final String[] split = docId.split(":");
                    final String type = split[0];
                    
                    Uri contentUri = null;
                    if ("image".equals(type)) {
                        contentUri = MediaStore.Images.Media.EXTERNAL_CONTENT_URI;
                    } else if ("video".equals(type)) {
                        contentUri = MediaStore.Video.Media.EXTERNAL_CONTENT_URI;
                    } else if ("audio".equals(type)) {
                        contentUri = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI;
                    }
                    
                    final String selection = "_id=?";
                    final String[] selectionArgs = new String[]{split[1]};
                    
                    realPath = getDataColumn(context, contentUri, selection, selectionArgs);
                }
            }
            // MediaStore (and general)
            else if ("content".equalsIgnoreCase(uri.getScheme())) {
                realPath = getDataColumn(context, uri, null, null);
            }
            // File
            else if ("file".equalsIgnoreCase(uri.getScheme())) {
                realPath = uri.getPath();
            }
        } else {
            // For older Android versions
            if ("content".equalsIgnoreCase(uri.getScheme())) {
                realPath = getDataColumn(context, uri, null, null);
            } else if ("file".equalsIgnoreCase(uri.getScheme())) {
                realPath = uri.getPath();
            }
        }
        
        // If still null, try to copy file to cache and return path
        if (realPath == null) {
            realPath = copyFileToCache(context, uri);
        }
        
        return realPath;
    }
    
    /**
     * Get data column from content URI
     */
    private static String getDataColumn(Context context, Uri uri, String selection, String[] selectionArgs) {
        Cursor cursor = null;
        final String column = "_data";
        final String[] projection = {column};
        
        try {
            cursor = context.getContentResolver().query(uri, projection, selection, selectionArgs, null);
            if (cursor != null && cursor.moveToFirst()) {
                final int column_index = cursor.getColumnIndexOrThrow(column);
                return cursor.getString(column_index);
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
        return null;
    }
    
    /**
     * Check if URI is external storage document
     */
    private static boolean isExternalStorageDocument(Uri uri) {
        return "com.android.externalstorage.documents".equals(uri.getAuthority());
    }
    
    /**
     * Check if URI is downloads document
     */
    private static boolean isDownloadsDocument(Uri uri) {
        return "com.android.providers.downloads.documents".equals(uri.getAuthority());
    }
    
    /**
     * Check if URI is media document
     */
    private static boolean isMediaDocument(Uri uri) {
        return "com.android.providers.media.documents".equals(uri.getAuthority());
    }
    
    /**
     * Copy file to cache directory and return path
     * Fallback method when direct path cannot be obtained
     */
    private static String copyFileToCache(Context context, Uri uri) {
        try {
            InputStream inputStream = context.getContentResolver().openInputStream(uri);
            if (inputStream != null) {
                File cacheFile = new File(context.getCacheDir(), "temp_" + System.currentTimeMillis() + ".jpg");
                FileOutputStream outputStream = new FileOutputStream(cacheFile);
                
                byte[] buffer = new byte[1024];
                int length;
                while ((length = inputStream.read(buffer)) > 0) {
                    outputStream.write(buffer, 0, length);
                }
                
                outputStream.close();
                inputStream.close();
                
                return cacheFile.getAbsolutePath();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
}




