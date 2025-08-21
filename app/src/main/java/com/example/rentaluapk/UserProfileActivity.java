package com.example.rentaluapk;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.imageview.ShapeableImageView;

public class UserProfileActivity extends AppCompatActivity {

    private ShapeableImageView backButtonfromProfile;
    private Button btnLogout;
    private TextView txtUsername, txtEmail, txtPassword;

    private SharedPreferences sharedPreferences;
    private DBHelper dbHelper;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.user_profile_activity);

        // Init DBHelper and SharedPreferences
        dbHelper = new DBHelper(this);
        sharedPreferences = getSharedPreferences("UserSession", Context.MODE_PRIVATE);

        // Bind views
        backButtonfromProfile = findViewById(R.id.btnBackProfile);
        btnLogout = findViewById(R.id.btnLogout);
        txtUsername = findViewById(R.id.txtUsername);
        txtEmail = findViewById(R.id.txtEmail);
        txtPassword = findViewById(R.id.txtPassword);

        // Load user data
        String userEmail = sharedPreferences.getString("user_email", null);
        if (userEmail != null) {
            txtEmail.setText(userEmail);

            String userName = dbHelper.getUserName(userEmail);
            txtUsername.setText(userName != null ? userName : "");

            String userPassword = dbHelper.getUserPassword(userEmail); // make sure DBHelper has this method
            txtPassword.setText(userPassword != null ? userPassword.replaceAll(".", "•") : "");
        }

        // Back button
        backButtonfromProfile.setOnClickListener(v -> finish());

        // Logout button
        btnLogout.setOnClickListener(v -> {
            SharedPreferences.Editor editor = sharedPreferences.edit();
            editor.clear();
            editor.apply();

            Intent intent = new Intent(UserProfileActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });
    }
}
