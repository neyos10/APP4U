package com.example.yourapplication4inscription.ui;

import android.content.SharedPreferences;
import androidx.appcompat.app.AppCompatActivity;
import com.example.yourapplication4inscription.api.ApiService;
import com.example.yourapplication4inscription.api.RetrofitClient;
import com.example.yourapplication4inscription.database.AppDatabase;
import com.example.yourapplication4inscription.database.UserDao;

/**
 * Base Activity class with common initialization and utilities
 */
public abstract class BaseActivity extends AppCompatActivity {
    protected ApiService apiService;
    protected SharedPreferences sharedPreferences;
    protected UserDao userDao;

    protected void initializeServices() {
        apiService = RetrofitClient.getApiService();
        sharedPreferences = getSharedPreferences("MyPrefs", MODE_PRIVATE);
        userDao = AppDatabase.getInstance(this).userDao();
    }

    protected String getToken() {
        return sharedPreferences.getString("token", null);
    }

    protected void saveToken(String token) {
        sharedPreferences.edit().putString("token", token).apply();
    }

    protected void saveUserInfo(int userId, String email, String userName) {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putInt("userId", userId);
        editor.putString("userEmail", email);
        editor.putString("userName", userName);
        editor.apply();
    }

    protected void logout() {
        new Thread(() -> {
            userDao.deleteAllUsers();
            runOnUiThread(() -> {
                sharedPreferences.edit().clear().apply();
            });
        }).start();
    }
}
