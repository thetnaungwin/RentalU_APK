package com.example.rentaluapk;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private static final int SPLASH_DELAY = 3000; // 3 seconds

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main); // This should point to your splash layout (rename if needed)

        // Load views
        ImageView logo = findViewById(R.id.logoImage);
        TextView appName = findViewById(R.id.appNameText);
        TextView tagline = findViewById(R.id.taglineText);
        ProgressBar progressBar = findViewById(R.id.loadingProgress);

        // Load animation
        Animation fadeIn = AnimationUtils.loadAnimation(this, R.anim.fade_in);
        logo.startAnimation(fadeIn);
        appName.startAnimation(fadeIn);
        tagline.startAnimation(fadeIn);
        progressBar.startAnimation(fadeIn); // optional

        // Start LoginActivity after delay
        new Handler().postDelayed(() -> {
            // Optional: hide progress bar before switching
            progressBar.setVisibility(ProgressBar.GONE);

            startActivity(new Intent(MainActivity.this, LoginActivity.class));
            finish();
        }, SPLASH_DELAY);
    }
}
