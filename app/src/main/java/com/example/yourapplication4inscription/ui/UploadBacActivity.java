package com.example.yourapplication4inscription.ui;

import android.Manifest;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.bumptech.glide.Glide;
import com.example.yourapplication4inscription.R;
import com.example.yourapplication4inscription.api.ApiService;
import com.example.yourapplication4inscription.api.RetrofitClient;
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
 * Upload BAC Activity - Simplified
 */
public class UploadBacActivity extends BaseUploadActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_upload_bac);

        initializeServices();

        ivBacPreview = findViewById(R.id.ivBacPreview);
        llPlaceholder = findViewById(R.id.llPlaceholder);
        btnSelectBac = findViewById(R.id.btnSelectBac);
        btnUploadBac = findViewById(R.id.btnUploadBac);
        progressBar = findViewById(R.id.progressBar);

        btnSelect = btnSelectBac;
        btnUpload = btnUploadBac;
        ivPreview = ivBacPreview;

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        setupUploadUI();
    }

    @Override
    protected void uploadFile(File file, String token) {
        RequestBody requestFile = RequestBody.create(MediaType.parse("image/*"), file);
        MultipartBody.Part body = MultipartBody.Part.createFormData("bac_document", file.getName(), requestFile);

        apiService.uploadBac("Bearer " + token, body).enqueue(new Callback<ApiResponse<String>>() {
            @Override
            public void onResponse(Call<ApiResponse<String>> call, Response<ApiResponse<String>> response) {
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    handleUploadSuccess();
                } else {
                    handleUploadError(response.body() != null ? response.body().getMessage() : null);
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<String>> call, Throwable t) {
                handleUploadError(t.getMessage());
            }
        });
    }

    private ImageView ivBacPreview;
    private Button btnSelectBac, btnUploadBac;
}
