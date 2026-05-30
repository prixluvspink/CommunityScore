package com.example.taskperf1;

import android.os.Bundle;
import android.widget.Button;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class LanguageActivity extends AppCompatActivity {

    RadioGroup rgLanguagePage;
    RadioButton rbLanguageEnglish, rbLanguageFilipino;
    Button btnSaveLanguage, btnBackLanguage;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_language);

        rgLanguagePage = findViewById(R.id.rgLanguagePage);
        rbLanguageEnglish = findViewById(R.id.rbLanguageEnglish);
        rbLanguageFilipino = findViewById(R.id.rbLanguageFilipino);
        btnSaveLanguage = findViewById(R.id.btnSaveLanguage);
        btnBackLanguage = findViewById(R.id.btnBackLanguage);

        if (AccessibilityHelper.isFilipino(this)) {
            rbLanguageFilipino.setChecked(true);
        } else {
            rbLanguageEnglish.setChecked(true);
        }

        btnSaveLanguage.setOnClickListener(v -> {
            int checked = rgLanguagePage.getCheckedRadioButtonId();

            if (checked == R.id.rbLanguageFilipino) {
                AccessibilityHelper.setLanguage(this, "Filipino");
            } else {
                AccessibilityHelper.setLanguage(this, "English");
            }

            Toast.makeText(this, "Language saved.", Toast.LENGTH_SHORT).show();
            finish();
        });

        btnBackLanguage.setOnClickListener(v -> finish());

        AccessibilityHelper.applyTheme(this, getWindow().getDecorView().getRootView());
    }
}