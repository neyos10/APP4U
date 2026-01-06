package com.example.yourapplication4inscription.ui;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.core.content.ContextCompat;

import com.bumptech.glide.Glide;
import com.example.yourapplication4inscription.models.ApiResponse;
import com.example.yourapplication4inscription.utils.RealPathUtil;

import java.io.File;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Base class for document upload activities
 */
public abstract class BaseUploadActivity extends BaseActivity {
    protected ImageView ivPreview;
    protected LinearLayout llPlaceholder;
    protected Button btnSelect, btnUpload;
    protected ProgressBar progressBar;
    protected Uri selectedImageUri;
    protected String imagePath;
    protected ActivityResultLauncher<Intent> imagePickerLauncher;
    protected ActivityResultLauncher<String> permissionLauncher;

    protected void setupUploadUI() {
        imagePickerLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    Uri uri = result.getData().getData();
                    if (uri != null) {
                        onImageSelected(uri);
                    }
                }
            }
        );

        permissionLauncher = registerForActivityResult(
            new ActivityResultContracts.RequestPermission(),
            isGranted -> {
                if (isGranted) openImagePicker();
                else Toast.makeText(this, "Permission denied", Toast.LENGTH_SHORT).show();
            }
        );

        btnSelect.setOnClickListener(v -> requestImagePermission());
        btnUpload.setOnClickListener(v -> performUpload());
        btnUpload.setEnabled(false);
    }

    protected void onImageSelected(Uri uri) {
        selectedImageUri = uri;
        llPlaceholder.setVisibility(View.GONE);
        ivPreview.setVisibility(View.VISIBLE);
        Glide.with(this).load(uri).into(ivPreview);
        imagePath = RealPathUtil.getRealPath(this, uri);
        btnUpload.setEnabled(true);
    }

    private void requestImagePermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE) 
                    == PackageManager.PERMISSION_GRANTED) {
                openImagePicker();
            } else {
                permissionLauncher.launch(Manifest.permission.READ_EXTERNAL_STORAGE);
            }
        } else {
            openImagePicker();
        }
    }

    private void openImagePicker() {
        Intent intent = new Intent(Intent.ACTION_PICK);
        intent.setType("image/*");
        imagePickerLauncher.launch(intent);
    }

    protected void performUpload() {
        if (imagePath == null || imagePath.isEmpty()) {
            Toast.makeText(this, "Please select an image", Toast.LENGTH_SHORT).show();
            return;
        }

        String token = getToken();
        if (token == null) {
            Toast.makeText(this, "Please login first", Toast.LENGTH_SHORT).show();
            return;
        }

        File file = new File(imagePath);
        if (!file.exists()) {
            Toast.makeText(this, "File not found", Toast.LENGTH_SHORT).show();
            return;
        }

        showProgress(true);
        uploadFile(file, token);
    }

    protected abstract void uploadFile(File file, String token);

    protected void handleUploadSuccess() {
        showProgress(false);
        Toast.makeText(this, "Upload successful!", Toast.LENGTH_SHORT).show();
        finish();
    }

    protected void handleUploadError(String errorMessage) {
        showProgress(false);
        Toast.makeText(this, errorMessage != null ? errorMessage : "Upload failed", Toast.LENGTH_SHORT).show();
    }

    protected void showProgress(boolean show) {
        progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
        btnUpload.setEnabled(!show);
        btnSelect.setEnabled(!show);
    }
}
