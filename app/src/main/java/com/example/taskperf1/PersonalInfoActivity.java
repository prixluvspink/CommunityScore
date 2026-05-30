package com.example.taskperf1;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class PersonalInfoActivity extends AppCompatActivity {

    private String oldUsername;

    EditText etEditFirstName, etEditLastName, etEditUsername;
    EditText etCurrentPassword, etNewPassword, etConfirmPassword;
    Button btnSavePersonalInfo, btnBackPersonalInfo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_personal_info);

        oldUsername = getIntent().getStringExtra(MainActivity.EXTRA_MESSAGE);
        if (oldUsername == null || oldUsername.trim().isEmpty()) oldUsername = "User";

        etEditFirstName = findViewById(R.id.etEditFirstName);
        etEditLastName = findViewById(R.id.etEditLastName);
        etEditUsername = findViewById(R.id.etEditUsername);
        etCurrentPassword = findViewById(R.id.etCurrentPassword);
        etNewPassword = findViewById(R.id.etNewPassword);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);

        btnSavePersonalInfo = findViewById(R.id.btnSavePersonalInfo);
        btnBackPersonalInfo = findViewById(R.id.btnBackPersonalInfo);

        etEditFirstName.setText(AuthStore.getFirstName(this, oldUsername));
        etEditLastName.setText(AuthStore.getLastName(this, oldUsername));
        etEditUsername.setText(oldUsername);

        btnBackPersonalInfo.setOnClickListener(v -> finish());

        btnSavePersonalInfo.setOnClickListener(v -> saveChanges());

        AccessibilityHelper.applyTheme(this, getWindow().getDecorView().getRootView());
    }

    private void saveChanges() {
        String firstName = etEditFirstName.getText().toString().trim();
        String lastName = etEditLastName.getText().toString().trim();
        String newUsername = etEditUsername.getText().toString().trim();

        String currentPassword = etCurrentPassword.getText().toString();
        String newPassword = etNewPassword.getText().toString();
        String confirmPassword = etConfirmPassword.getText().toString();

        if (firstName.isEmpty()) {
            etEditFirstName.setError("First name required");
            etEditFirstName.requestFocus();
            return;
        }

        if (lastName.isEmpty()) {
            etEditLastName.setError("Last name required");
            etEditLastName.requestFocus();
            return;
        }

        if (newUsername.isEmpty()) {
            etEditUsername.setError("Username required");
            etEditUsername.requestFocus();
            return;
        }

        if (currentPassword.isEmpty()) {
            etCurrentPassword.setError("Enter current password to save changes");
            etCurrentPassword.requestFocus();
            return;
        }

        if (!AuthStore.isValidLogin(this, oldUsername, currentPassword)) {
            etCurrentPassword.setError("Wrong current password");
            etCurrentPassword.requestFocus();
            Toast.makeText(this, "Current password is incorrect.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!newPassword.isEmpty() || !confirmPassword.isEmpty()) {
            if (newPassword.isEmpty()) {
                etNewPassword.setError("Enter new password");
                etNewPassword.requestFocus();
                return;
            }

            if (!newPassword.equals(confirmPassword)) {
                etConfirmPassword.setError("Passwords do not match");
                etConfirmPassword.requestFocus();
                return;
            }
        }

        if (!newUsername.equals(oldUsername) && AuthStore.usernameExists(this, newUsername)) {
            etEditUsername.setError("Username already exists");
            etEditUsername.requestFocus();
            return;
        }

        boolean success = AuthStore.updateAccount(
                this,
                oldUsername,
                newUsername,
                firstName,
                lastName,
                newPassword
        );

        if (!success) {
            Toast.makeText(this, "Failed to update account.", Toast.LENGTH_SHORT).show();
            return;
        }

        Toast.makeText(this, "Account updated. Please login again.", Toast.LENGTH_LONG).show();

        Intent intent = new Intent(PersonalInfoActivity.this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}