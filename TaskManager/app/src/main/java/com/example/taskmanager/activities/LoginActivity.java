// Make sure this package name is correct
package com.example.taskmanager.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.example.taskmanager.R; // Make sure R is imported

public class LoginActivity extends AppCompatActivity {

    private EditText etEmail;
    private EditText etPassword;
    private Button btnLogin;
    private TextView tvGoToRegister;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);


        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        tvGoToRegister = findViewById(R.id.tvGoToRegister);


        final com.example.taskmanager.database.DatabaseHelper databaseHelper = new com.example.taskmanager.database.DatabaseHelper(
                this);


        btnLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String email = etEmail.getText().toString().trim();
                String password = etPassword.getText().toString().trim();

                if (email.isEmpty() || password.isEmpty()) {
                    android.widget.Toast.makeText(LoginActivity.this, "Veuillez remplir tous les champs",
                            android.widget.Toast.LENGTH_SHORT).show();
                    return;
                }

                com.example.taskmanager.models.User user = databaseHelper.authenticateUser(email, password);

                if (user != null) {
                    Intent intent = new Intent(LoginActivity.this, DashboardActivity.class);
                    intent.putExtra("USER_ID", user.getId());
                    startActivity(intent);
                    finish();
                } else {
                    android.widget.Toast.makeText(LoginActivity.this, "Email ou mot de passe incorrect",
                            android.widget.Toast.LENGTH_SHORT).show();
                }
            }
        });


        tvGoToRegister.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent registerIntent = new Intent(LoginActivity.this, RegisterActivity.class);
                startActivity(registerIntent);
            }
        });
    }
}
