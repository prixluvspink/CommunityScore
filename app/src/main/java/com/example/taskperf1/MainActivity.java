package com.example.taskperf1;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    public static final String EXTRA_MESSAGE = "com.example.taskperf1.MESSAGE";

    private EditText etUsername, etPassword;
    private Button btnLogin;
    private TextView tvCreateAccount;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        etUsername = findViewById(R.id.etUsername);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        tvCreateAccount = findViewById(R.id.tvCreateAccount);

        AuthStore.clearCurrentUser(this);

        btnLogin.setOnClickListener(v -> {
            String username = etUsername.getText().toString().trim();
            String password = etPassword.getText().toString();

            if (username.isEmpty()) {
                etUsername.setError("Username required");
                etUsername.requestFocus();
                Toast.makeText(getApplicationContext(), "Please enter username", Toast.LENGTH_SHORT).show();
                return;
            }

            if (password.isEmpty()) {
                etPassword.setError("Password required");
                etPassword.requestFocus();
                Toast.makeText(getApplicationContext(), "Please enter password", Toast.LENGTH_SHORT).show();
                return;
            }

            if (!AuthStore.isValidLogin(MainActivity.this, username, password)) {
                Toast.makeText(getApplicationContext(), "Invalid username or password", Toast.LENGTH_LONG).show();
                return;
            }

            AuthStore.setCurrentUser(MainActivity.this, username);

            if (AuthStore.isAdmin(MainActivity.this, username)) {
                Toast.makeText(getApplicationContext(), "Admin login successful", Toast.LENGTH_SHORT).show();

                Intent intent = new Intent(MainActivity.this, ScoresActivity.class);
                intent.putExtra(EXTRA_MESSAGE, username);
                startActivity(intent);
                finish();

            } else {
                Toast.makeText(getApplicationContext(), "Login successful as " + username, Toast.LENGTH_SHORT).show();

                Intent intent = new Intent(MainActivity.this, MainActivity3.class);
                intent.putExtra(EXTRA_MESSAGE, username);
                startActivity(intent);
                finish();
            }
        });

        tvCreateAccount.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, MainActivity2.class))
        );
    }
}