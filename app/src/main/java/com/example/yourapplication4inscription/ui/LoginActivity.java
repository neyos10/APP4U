package com.example.yourapplication4inscription.ui;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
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

public class LoginActivity extends BaseActivity {
    private EditText etEmail, etPassword;
    private Button btnLogin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        initializeServices();

        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);

        if (getToken() != null) {
            navigateToDashboard();
            return;
        }

        btnLogin.setOnClickListener(v -> loginUser());
        findViewById(R.id.tvRegister).setOnClickListener(v -> 
            startActivity(new Intent(this, RegisterActivity.class))
        );
    }

    private void loginUser() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Please enter email and password.", Toast.LENGTH_SHORT).show();
            return;
        }

        btnLogin.setEnabled(false);
        btnLogin.setText("Logging in...");

        // Make the API call to the /login endpoint
        apiService.login(email, password).enqueue(new Callback<ApiResponse<User>>() {
            @Override
            public void onResponse(Call<ApiResponse<User>> call, Response<ApiResponse<User>> response) {
                btnLogin.setEnabled(true);
                btnLogin.setText("Login");

                // Case 1: The request was successful (e.g., HTTP 200 OK)
                if (response.isSuccessful() && response.body() != null) {
                    ApiResponse<User> apiResponse = response.body();
                    // Check the 'success' flag inside the JSON response
                    if (apiResponse.isSuccess()) {
                        handleSuccessfulLogin(apiResponse.getData(), apiResponse.getToken());
                    } else {
                        // The server handled the request but returned a business logic error (e.g., wrong phase of the moon)
                        Toast.makeText(LoginActivity.this, "API Info: " + apiResponse.getMessage(), Toast.LENGTH_LONG).show();
                    }
                } else {
                    // Case 2: The request failed (e.g., HTTP 401 Unauthorized, 404 Not Found)
                    handleApiError(response);
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<User>> call, Throwable t) {
                // Case 3: A network error occurred (e.g., no internet, server is down)
                btnLogin.setEnabled(true);
                btnLogin.setText("Login");
                Toast.makeText(LoginActivity.this, "Network Error: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void handleSuccessfulLogin(User user, String token) {
        if (token == null || user == null) {
            Toast.makeText(this, "Login failed: Missing server data", Toast.LENGTH_SHORT).show();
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
            entity.setBacDocument(user.getBacDocument());
            entity.setCinDocument(user.getCinDocument());
            userDao.insertUser(entity);

            runOnUiThread(() -> {
                Toast.makeText(LoginActivity.this, "Login successful!", Toast.LENGTH_SHORT).show();
                navigateToDashboard();
            });
        }).start();
    }

    private void navigateToDashboard() {
        startActivity(new Intent(this, DashboardActivity.class));
        finish();
    }

    private void handleApiError(Response<?> response) {
        String errorMessage = "Login failed. Please try again.";
        // Try to parse the error message from the server's JSON response
        if (response.errorBody() != null) {
            try {
                String errorBody = response.errorBody().string();
                ApiResponse<?> errorResponse = new Gson().fromJson(errorBody, ApiResponse.class);
                if (errorResponse != null && errorResponse.getMessage() != null) {
                    errorMessage = errorResponse.getMessage();
                }
            } catch (Exception e) {
                Log.e("LoginActivity", "Error parsing error body", e);
            }
        }
        Toast.makeText(this, errorMessage, Toast.LENGTH_LONG).show();
    }
}
