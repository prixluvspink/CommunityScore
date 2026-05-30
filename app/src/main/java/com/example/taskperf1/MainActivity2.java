package com.example.taskperf1;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity2 extends AppCompatActivity {


    private EditText etFirstName, etLastName, etNewUsername, etNewPassword, etConfirmPassword;


    private Button btnSignUp;
    private TextView tvBackToLogin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main2);


        etFirstName = findViewById(R.id.etFirstName);
        etLastName = findViewById(R.id.etLastName);
        etNewUsername = findViewById(R.id.etNewUsername);
        etNewPassword = findViewById(R.id.etNewPassword);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);

        btnSignUp = findViewById(R.id.btnSignUp);
        tvBackToLogin = findViewById(R.id.tvBackToLogin);

        btnSignUp.setOnClickListener(v -> {
            String firstName = etFirstName.getText().toString().trim();
            String lastName = etLastName.getText().toString().trim();
            String user = etNewUsername.getText().toString().trim();
            String pass = etNewPassword.getText().toString();
            String confirm = etConfirmPassword.getText().toString();


            if (firstName.isEmpty()) {
                etFirstName.setError("First name required");
                etFirstName.requestFocus();
                Toast.makeText(this, "Please enter first name", Toast.LENGTH_SHORT).show();
                return;
            }

            if (lastName.isEmpty()) {
                etLastName.setError("Last name required");
                etLastName.requestFocus();
                Toast.makeText(this, "Please enter last name", Toast.LENGTH_SHORT).show();
                return;
            }

            if (user.isEmpty()) {
                etNewUsername.setError("Username required");
                etNewUsername.requestFocus();
                Toast.makeText(this, "Please enter username", Toast.LENGTH_SHORT).show();
                return;
            }

            if (pass.isEmpty()) {
                etNewPassword.setError("Password required");
                etNewPassword.requestFocus();
                Toast.makeText(this, "Please enter password", Toast.LENGTH_SHORT).show();
                return;
            }

            if (confirm.isEmpty()) {
                etConfirmPassword.setError("Confirm password required");
                etConfirmPassword.requestFocus();
                Toast.makeText(this, "Please confirm password", Toast.LENGTH_SHORT).show();
                return;
            }


            if (!pass.equals(confirm)) {
                etConfirmPassword.setError("Passwords do not match");
                etConfirmPassword.requestFocus();
                Toast.makeText(this, "Passwords do not match.", Toast.LENGTH_SHORT).show();
                return;
            }


            boolean ok = AuthStore.register(this, firstName, lastName, user, pass);
            if (!ok) {
                etNewUsername.setError("Username already exists");
                etNewUsername.requestFocus();
                Toast.makeText(this, "Username already exists. Try another.", Toast.LENGTH_LONG).show();
                return;
            }

            Toast.makeText(this, "Account created! Please log in.", Toast.LENGTH_LONG).show();
            startActivity(new Intent(MainActivity2.this, MainActivity.class));
            finish();
        });

        tvBackToLogin.setOnClickListener(v -> {
            startActivity(new Intent(MainActivity2.this, MainActivity.class));
            finish();
        });
    }
}