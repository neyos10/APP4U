package com.example.yourapplication4inscription.ui;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.viewpager2.widget.ViewPager2;

import com.example.yourapplication4inscription.R;
import com.example.yourapplication4inscription.adapters.FactsAdapter;
import com.example.yourapplication4inscription.api.ApiService;
import com.example.yourapplication4inscription.api.RetrofitClient;
import com.example.yourapplication4inscription.database.AppDatabase;
import com.example.yourapplication4inscription.database.UserDao;
import com.example.yourapplication4inscription.database.UserEntity;
import com.example.yourapplication4inscription.models.ApiResponse;
import com.example.yourapplication4inscription.models.ApplicationStatus;
import com.example.yourapplication4inscription.models.User;

import java.util.Arrays;
import java.util.Timer;
import java.util.TimerTask;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class DashboardActivity extends AppCompatActivity {
    private TextView tvWelcome, tvEmail, tvBacStatus, tvCinStatus, tvFinalMessage, tvStatusMessage;
    private Button btnViewStatus, btnUploadBac, btnUploadCin;
    private LinearLayout llStatusTracker;
    private ViewPager2 viewPagerFacts;
    private FactsAdapter factsAdapter;
    private Timer timer;
    private SharedPreferences sharedPreferences;
    private UserDao userDao;
    private ApiService apiService;

    private final String[] universityFacts = {
        "Did you know? Our alumni have founded 3 unicorns in the last 5 years.",
        "We have a 98% post-graduation employment rate within 6 months.",
        "Our Computer Science program is ranked #1 in the region for innovation.",
        "Students have access to over 200 international exchange programs.",
        "Our campus library holds over 1 million physical and digital resources."
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        initializeServices();
        initializeViews();
        setupUI();
    }

    private void initializeServices() {
        sharedPreferences = getSharedPreferences("MyPrefs", MODE_PRIVATE);
        userDao = AppDatabase.getInstance(this).userDao();
        apiService = RetrofitClient.getApiService();
    }

    private void initializeViews() {
        tvWelcome = findViewById(R.id.tvWelcome);
        tvEmail = findViewById(R.id.tvEmail);
        tvBacStatus = findViewById(R.id.tvBacStatus);
        tvCinStatus = findViewById(R.id.tvCinStatus);
        tvFinalMessage = findViewById(R.id.tvFinalMessage);
        tvStatusMessage = findViewById(R.id.tvStatusMessage);
        btnViewStatus = findViewById(R.id.btnViewStatus);
        llStatusTracker = findViewById(R.id.llStatusTracker);
        viewPagerFacts = findViewById(R.id.viewPagerFacts);
        btnUploadBac = findViewById(R.id.btnUploadBac);
        btnUploadCin = findViewById(R.id.btnUploadCin);
    }

    private void setupUI() {
        loadUserInfo();
        setupFactsViewPager();
        setupStatusTracker();
        setupClickListeners();
    }

    private void setupClickListeners() {
        findViewById(R.id.btnLogout).setOnClickListener(v -> {
            logout();
        });
        btnUploadBac.setOnClickListener(v -> startActivity(new Intent(this, UploadBacActivity.class)));
        btnUploadCin.setOnClickListener(v -> startActivity(new Intent(this, UploadCinActivity.class)));
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadUserInfo();
    }

    private void loadUserInfo() {
        new Thread(() -> {
            UserEntity user = userDao.getCurrentUser();
            runOnUiThread(() -> {
                if (user != null) {
                    tvWelcome.setText("WELCOME, " + user.getName().toUpperCase() + "!");
                    tvEmail.setText(user.getEmail());
                    updateDocumentStatus(tvBacStatus, btnUploadBac, user.getBacDocument());
                    updateDocumentStatus(tvCinStatus, btnUploadCin, user.getCinDocument());
                } else {
                    String name = sharedPreferences.getString("userName", "User");
                    tvWelcome.setText("WELCOME, " + name.toUpperCase() + "!");
                }
            });
        }).start();
    }

    private void updateDocumentStatus(TextView statusView, Button uploadBtn, String documentPath) {
        boolean hasDocument = documentPath != null && !documentPath.isEmpty();
        statusView.setText(hasDocument ? "✓ UPLOADED" : "Not uploaded");
        statusView.setTextColor(getResources().getColor(
            hasDocument ? R.color.text_gold : R.color.text_secondary, null));
        uploadBtn.setVisibility(hasDocument ? View.GONE : View.VISIBLE);
    }

    private void setupFactsViewPager() {
        factsAdapter = new FactsAdapter(Arrays.asList(universityFacts));
        viewPagerFacts.setAdapter(factsAdapter);
        
        timer = new Timer();
        timer.schedule(new TimerTask() {
            @Override
            public void run() {
                runOnUiThread(() -> {
                    if (factsAdapter.getItemCount() > 0) {
                        int next = (viewPagerFacts.getCurrentItem() + 1) % factsAdapter.getItemCount();
                        viewPagerFacts.setCurrentItem(next, true);
                    }
                });
            }
        }, 5000, 7000);
    }

    private void setupStatusTracker() {
        btnViewStatus.setOnClickListener(v -> {
            if (llStatusTracker.getVisibility() == View.GONE) {
                llStatusTracker.setVisibility(View.VISIBLE);
                btnViewStatus.setText("Hide Application Status");
                fetchApplicationStatus();
            } else {
                llStatusTracker.setVisibility(View.GONE);
                btnViewStatus.setText("View Application Status");
            }
        });
    }

    private void fetchApplicationStatus() {
        tvStatusMessage.setText("Fetching status...");
        tvStatusMessage.setVisibility(View.VISIBLE);
        resetStatusSteps();

        String token = getToken();
        if (token == null) {
            tvStatusMessage.setText("Please login to view status");
            return;
        }

        apiService.getStatus("Bearer " + token).enqueue(new Callback<ApiResponse<ApplicationStatus>>() {
            @Override
            public void onResponse(Call<ApiResponse<ApplicationStatus>> call, Response<ApiResponse<ApplicationStatus>> response) {
                tvStatusMessage.setVisibility(View.GONE);
                if (response.isSuccessful() && response.body() != null && response.body().getData() != null) {
                    updateStatusDisplay(response.body().getData());
                } else {
                    tvStatusMessage.setText("No application submitted yet");
                    tvStatusMessage.setVisibility(View.VISIBLE);
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<ApplicationStatus>> call, Throwable t) {
                tvStatusMessage.setText("Failed to fetch status");
                tvStatusMessage.setVisibility(View.VISIBLE);
            }
        });
    }

    private void updateStatusDisplay(ApplicationStatus status) {
        if (status == null || status.getStatus() == null) return;

        String st = status.getStatus();
        updateStep(findViewById(R.id.step1), "Dossier soumis", true, true);

        if (st.contains("reçu") || st.contains("vérification")) {
            updateStep(findViewById(R.id.step2), "Dossier reçu", true, true);
        }

        if (st.contains("évaluation")) {
            updateStep(findViewById(R.id.step3), "En cours de vérification", true, true);
            updateStep(findViewById(R.id.step4), "En cours d'évaluation", true, true);
        }

        boolean isAccepted = st.contains("Accepté") || st.contains("acceptée");
        if (isAccepted || st.contains("Refusé") || st.contains("refusée")) {
            updateStep(findViewById(R.id.step5),
                isAccepted ? "Décision: Accepté" : "Décision: Refusé", true, isAccepted);
            tvFinalMessage.setVisibility(View.VISIBLE);
            tvFinalMessage.setText(isAccepted ? 
                "Félicitations ! Votre candidature a été acceptée." :
                "Votre candidature n'a pas été retenue.");
        }
    }

    private void updateStep(View stepView, String text, boolean isCompleted, boolean isSuccess) {
        if (stepView == null) return;
        
        ImageView icon = stepView.findViewById(R.id.ivStatusIcon);
        TextView statusText = stepView.findViewById(R.id.tvStatusText);

        statusText.setText(text);
        if (isCompleted) {
            icon.setImageResource(R.drawable.ic_status_complete);
            int color = isSuccess ? R.color.success_color : R.color.error_color;
            icon.setColorFilter(getResources().getColor(color, null));
            statusText.setTextColor(getResources().getColor(color, null));
        } else {
            icon.setImageResource(R.drawable.ic_status_pending);
            icon.setColorFilter(getResources().getColor(R.color.text_hint, null));
            statusText.setTextColor(getResources().getColor(R.color.text_secondary, null));
        }
    }

    private void resetStatusSteps() {
        updateStep(findViewById(R.id.step1), "Dossier soumis", false, true);
        updateStep(findViewById(R.id.step2), "Dossier reçu", false, true);
        updateStep(findViewById(R.id.step3), "En cours de vérification", false, true);
        updateStep(findViewById(R.id.step4), "En cours d'évaluation", false, true);
        updateStep(findViewById(R.id.step5), "Décision finale", false, true);
        tvFinalMessage.setVisibility(View.GONE);
    }

    private String getToken() {
        return sharedPreferences.getString("token", null);
    }

    private void logout() {
        new Thread(() -> {
            userDao.deleteAllUsers();
            runOnUiThread(() -> {
                sharedPreferences.edit().clear().apply();
                Toast.makeText(this, "Logged out successfully", Toast.LENGTH_SHORT).show();
                startActivity(new Intent(this, LoginActivity.class)
                    .setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK));
                finish();
            });
        }).start();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (timer != null) {
            timer.cancel();
        }
    }
}
