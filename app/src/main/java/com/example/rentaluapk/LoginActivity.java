package com.example.rentaluapk;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class LoginActivity extends AppCompatActivity {

    private EditText emailInput, passwordInput;
    private Button loginButton;
    private DBHelper dbhelper;
    private SharedPreferences sharedPreferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.login_activity);

        emailInput = findViewById(R.id.emailInput);
        passwordInput = findViewById(R.id.passwordInput);
        loginButton = findViewById(R.id.loginButton);
        dbhelper = new DBHelper(this);
        sharedPreferences = getSharedPreferences("UserSession", Context.MODE_PRIVATE);

        TextView signupPrompt = findViewById(R.id.signupPrompt);
        signupPrompt.setOnClickListener(view -> {
            Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
            startActivity(intent);
        });

        loginButton.setOnClickListener(view -> {
            loginUser();
        });
    }

    private void loginUser(){

        String lEmail= emailInput.getText().toString().trim();
        String lPassword = passwordInput.getText().toString().trim();

        if (TextUtils.isEmpty(lEmail)){
            emailInput.setError("Email is required!");
            emailInput.requestFocus();
            return;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(lEmail).matches()){
            emailInput.setError("Pls enter valid email");
            emailInput.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(lPassword)){
            passwordInput.setError("Password is required");
            passwordInput.requestFocus();
            return;
        }

        if (dbhelper.validateLogin(lEmail, lPassword)){
            Toast.makeText(this, "Login successful", Toast.LENGTH_SHORT).show();
            SharedPreferences.Editor editor = sharedPreferences.edit();
            editor.putString("user_email", lEmail);
            editor.apply();

            Intent i = new Intent(LoginActivity.this, HomeActivity.class);
            startActivity(i);
            finish();
        }else{
            Toast.makeText(this, "Invalid email or password", Toast.LENGTH_SHORT).show();
        }
    }
}
