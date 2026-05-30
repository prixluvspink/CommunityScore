package com.example.taskperf1;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity3 extends AppCompatActivity {

    private String username;
    private TextView tvWelcome;
    private Button btnStart;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main3);

        tvWelcome = findViewById(R.id.tvWelcome);
        btnStart = findViewById(R.id.btnStart);

        username = getIntent().getStringExtra(MainActivity.EXTRA_MESSAGE);
        if (username == null || username.trim().isEmpty()) {
            username = "User";
        }

        updateText();

        btnStart.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity3.this, HomeActivity.class);
            intent.putExtra(MainActivity.EXTRA_MESSAGE, username);
            startActivity(intent);
            finish();
        });

        AccessibilityHelper.applyTheme(this, getWindow().getDecorView().getRootView());
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateText();
        AccessibilityHelper.applyTheme(this, getWindow().getDecorView().getRootView());
    }

    private void updateText() {
        if (AccessibilityHelper.isFilipino(this)) {
            tvWelcome.setText("Maligayang pagdating sa Community Score, " + username + "!\nTumulong sa pagpapabuti ng komunidad.");
            btnStart.setText("Simulan ang Rating");
        } else {
            tvWelcome.setText("Welcome to Community Score, " + username + "!\nHelp improve your community.");
            btnStart.setText("Start Rating");
        }
    }
}