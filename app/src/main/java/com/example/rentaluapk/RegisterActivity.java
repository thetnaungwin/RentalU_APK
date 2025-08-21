package com.example.rentaluapk;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

public class RegisterActivity extends AppCompatActivity {

    private EditText editTextName,editTextEmail,editTextPassword,editTextConfirmPassword;
    private DBHelper dbHelper;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.signup_activity);

        editTextName=findViewById(R.id.nameInput);
        editTextEmail=findViewById(R.id.emailInput);
        editTextPassword=findViewById(R.id.passwordInput);
        editTextConfirmPassword=findViewById(R.id.confirmPasswordInput);
        dbHelper = new DBHelper(this);

        TextView loginPrompt = findViewById(R.id.loginPrompt);
        loginPrompt.setOnClickListener(view -> {
            Intent intent = new Intent(RegisterActivity.this, LoginActivity.class);
            startActivity(intent);
        });
        Button signupButton = findViewById(R.id.signupButton);
        signupButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                registerUser();
            }
        });
    }

    private void registerUser(){
        String RName=editTextName.getText().toString().trim();
        String REmail= editTextEmail.getText().toString().trim();
        String RPassword = editTextPassword.getText().toString().trim();
        String RConfirmPassword=editTextConfirmPassword.getText().toString();

        if (TextUtils.isEmpty(RName)){
            editTextName.setError("Email is required!");
            editTextName.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(REmail)){
            editTextEmail.setError("Email is required!");
            editTextEmail.requestFocus();
            return;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(REmail).matches()){
            editTextEmail.setError("Pls enter valid email");
            editTextEmail.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(RPassword)){
            editTextPassword.setError("Password is required");
            editTextPassword.requestFocus();
            return;
        }

        if (RPassword.length() <6 ){
            editTextPassword.setError("Password must be more 6 word.");
            editTextPassword.requestFocus();
            return;
        }

        if (!RPassword.equals(RConfirmPassword)){
            editTextConfirmPassword.setError("Confirm Password is wrong!");
            editTextConfirmPassword.requestFocus();
            return;
        }

        if (!dbHelper.checkUserEmail(REmail)){

            Boolean isRegistered = dbHelper.registerUser(RName,REmail, RPassword);
            if (isRegistered){
                Toast.makeText(this, "Registration successfull", Toast.LENGTH_SHORT).show();
                Intent i = new Intent(RegisterActivity.this, LoginActivity.class);
                startActivity(i);
            }else{
                Toast.makeText(this, "Registration failed", Toast.LENGTH_SHORT).show();
            }

        }else{
            editTextEmail.setError("Email already exists.");
            editTextEmail.requestFocus();
        }
    }
}
