package com.example.yourapplication4inscription.ui;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.yourapplication4inscription.R;
import com.example.yourapplication4inscription.api.ApiService;
import com.example.yourapplication4inscription.api.RetrofitClient;
import com.example.yourapplication4inscription.database.AppDatabase;
import com.example.yourapplication4inscription.database.UserDao;
import com.example.yourapplication4inscription.database.UserEntity;
import com.example.yourapplication4inscription.models.ApiResponse;
import com.example.yourapplication4inscription.models.User;
import com.google.gson.Gson;

import java.io.IOException;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RegisterActivity extends BaseActivity {
    private EditText etName, etEmail, etPassword, etConfirmPassword;
    private Button btnRegister;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        initializeServices();

        etName = findViewById(R.id.etName);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);
        btnRegister = findViewById(R.id.btnRegister);

        btnRegister.setOnClickListener(v -> registerUser());
        findViewById(R.id.tvLogin).setOnClickListener(v -> {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });
    }

    private void registerUser() {
        String name = etName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        String confirmPassword = etConfirmPassword.getText().toString().trim();

        if (name.isEmpty() || email.isEmpty() || password.isEmpty() || !password.equals(confirmPassword)) {
            Toast.makeText(this, "Please fill all fields correctly.", Toast.LENGTH_SHORT).show();
            return;
        }

        btnRegister.setEnabled(false);
        btnRegister.setText("Registering...");

        apiService.register(name, email, password).enqueue(new Callback<ApiResponse<User>>() {
            @Override
            public void onResponse(Call<ApiResponse<User>> call, Response<ApiResponse<User>> response) {
                btnRegister.setEnabled(true);
                btnRegister.setText(R.string.register);

                if (response.isSuccessful() && response.body() != null) {
                    ApiResponse<User> apiResponse = response.body();
                    if (apiResponse.isSuccess()) {
                        handleSuccessfulRegistration(apiResponse.getData(), apiResponse.getToken());
                    } else {
                        Toast.makeText(RegisterActivity.this, apiResponse.getMessage(), Toast.LENGTH_LONG).show();
                    }
                } else {
                    handleApiError(response);
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<User>> call, Throwable t) {
                btnRegister.setEnabled(true);
                btnRegister.setText(R.string.register);
                Toast.makeText(RegisterActivity.this, "Network error: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void handleSuccessfulRegistration(User user, String token) {
        if (user == null || token == null) {
            Toast.makeText(this, "Registration failed", Toast.LENGTH_SHORT).show();
            return;
        }

        saveToken(token);
        saveUserInfo(user.getId(), user.getEmail(), user.getName());

        new Thread(() -> {
            UserEntity entity = new UserEntity();
            entity.setId(user.getId());
            entity.setName(user.getName());
            entity.setEmail(user.getEmail());
            entity.setToken(token);
            userDao.insertUser(entity);

            runOnUiThread(() -> {
                Toast.makeText(RegisterActivity.this, "Registration successful!", Toast.LENGTH_SHORT).show();
                startActivity(new Intent(this, DashboardActivity.class));
                finish();
            });
        }).start();
    }

    private void handleApiError(Response<?> response) {
        try {
            if (response.errorBody() != null) {
                String errorBody = response.errorBody().string();
                Gson gson = new Gson();
                ApiResponse<?> errorResponse = gson.fromJson(errorBody, ApiResponse.class);
                Toast.makeText(this, errorResponse.getMessage(), Toast.LENGTH_LONG).show();
            } else {
                Toast.makeText(this, "Registration failed. Please try again.", Toast.LENGTH_LONG).show();
            }
        } catch (IOException e) {
            Log.e("RegisterActivity", "Error parsing error body", e);
            Toast.makeText(this, "An unexpected error occurred.", Toast.LENGTH_LONG).show();
        }
    }
}
