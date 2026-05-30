package com.example.taskperf1;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.Iterator;

public class ProfileActivity extends AppCompatActivity {

    private String username = "User";
    private boolean isAdmin = false;

    TextView tvProfileName, tvProfileUsername, tvAccountType, tvTotalFeedback, tvLanguage, tvDarkMode;
    Button btnBackProfile;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        username = getIntent().getStringExtra(MainActivity.EXTRA_MESSAGE);

        if (username == null || username.trim().isEmpty()) {
            username = AuthStore.getCurrentUser(this);
        }

        if (username == null || username.trim().isEmpty()) {
            username = "User";
        }

        AuthStore.setCurrentUser(this, username);

        isAdmin = AuthStore.isAdmin(this, username);

        tvProfileName = findViewById(R.id.tvProfileName);
        tvProfileUsername = findViewById(R.id.tvProfileUsername);
        tvAccountType = findViewById(R.id.tvAccountType);
        tvTotalFeedback = findViewById(R.id.tvTotalFeedback);
        tvLanguage = findViewById(R.id.tvLanguage);
        tvDarkMode = findViewById(R.id.tvDarkMode);
        btnBackProfile = findViewById(R.id.btnBackProfile);

        loadProfileInfo();

        btnBackProfile.setOnClickListener(v -> finish());

        AccessibilityHelper.applyTheme(this, getWindow().getDecorView().getRootView());
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadProfileInfo();
    }

    private void loadProfileInfo() {
        String fullName = AuthStore.getFullName(this, username);

        if (fullName.trim().isEmpty()) {
            fullName = isAdmin ? "System Administrator" : "Community User";
        }

        tvProfileName.setText(fullName);
        tvProfileUsername.setText("@" + username);

        String accountType = AuthStore.getAccountType(this, username);
        tvAccountType.setText("Account Type: " + accountType);

        if (isAdmin) {
            tvTotalFeedback.setText("Total Reports in System: " + countAllReports());
        } else {
            tvTotalFeedback.setText("My Total Reports Submitted: " + countReportsByUser(username));
        }

        tvLanguage.setText("Language: " + AccessibilityHelper.getLanguage(this));
        tvDarkMode.setText("Dark Mode: " + (AccessibilityHelper.isDarkModeEnabled(this) ? "ON" : "OFF"));
    }

    private int countAllReports() {
        int total = 0;

        try {
            JSONObject root = StatsStore.readAll(this);

            total += countBucketAll(root.optJSONObject("services"));
            total += countBucketAll(root.optJSONObject("others"));

        } catch (Exception e) {
            e.printStackTrace();
        }

        return total;
    }

    private int countReportsByUser(String targetUsername) {
        int total = 0;

        try {
            JSONObject root = StatsStore.readAll(this);

            total += countBucketByUser(root.optJSONObject("services"), targetUsername);
            total += countBucketByUser(root.optJSONObject("others"), targetUsername);

        } catch (Exception e) {
            e.printStackTrace();
        }

        return total;
    }

    private int countBucketAll(JSONObject bucket) {
        int total = 0;

        try {
            if (bucket == null) {
                return 0;
            }

            Iterator<String> keys = bucket.keys();

            while (keys.hasNext()) {
                String serviceName = keys.next();
                JSONObject item = bucket.optJSONObject(serviceName);

                if (item == null) {
                    continue;
                }

                JSONArray entries = item.optJSONArray("entries");

                if (entries != null) {
                    total += entries.length();
                }

                JSONArray oldFeedback = item.optJSONArray("feedback");

                if (oldFeedback != null) {
                    total += oldFeedback.length();
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return total;
    }

    private int countBucketByUser(JSONObject bucket, String targetUsername) {
        int total = 0;

        try {
            if (bucket == null) {
                return 0;
            }

            Iterator<String> keys = bucket.keys();

            while (keys.hasNext()) {
                String serviceName = keys.next();
                JSONObject item = bucket.optJSONObject(serviceName);

                if (item == null) {
                    continue;
                }

                JSONArray entries = item.optJSONArray("entries");

                if (entries == null) {
                    continue;
                }

                for (int i = 0; i < entries.length(); i++) {
                    JSONObject entry = entries.optJSONObject(i);

                    if (entry == null) {
                        continue;
                    }

                    String reportUser = entry.optString("username", "");

                    if (reportUser.equalsIgnoreCase(targetUsername)) {
                        total++;
                    }
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return total;
    }
}