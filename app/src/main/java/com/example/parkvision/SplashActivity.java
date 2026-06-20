package com.example.parkvision;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.appcompat.app.AppCompatActivity;

public class SplashActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        SharedPreferences prefs = getSharedPreferences("ParkVisionPrefs", Context.MODE_PRIVATE);
        boolean isKannada = "kn".equals(prefs.getString("app_language", "en"));

        android.widget.TextView tvSplashTagline = findViewById(R.id.tvSplashTagline);
        android.widget.TextView tvSplashFooter = findViewById(R.id.tvSplashFooter);

        if (isKannada) {
            if (tvSplashTagline != null) tvSplashTagline.setText("ಎಐ ಚಾಲಿತ ಪಾರ್ಕಿಂಗ್ ಇಂಟೆಲಿಜೆನ್ಸ್");
            if (tvSplashFooter != null) tvSplashFooter.setText("ಬೆಂಗಳೂರು ಸ್ಮಾರ್ಟ್ ಸಿಟಿ ಮೂಲಸೌಕರ್ಯ");
        }

        // Simulate initialization / auth check delay of 1.5 seconds
        new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
            @Override
            public void run() {
                checkAuthAndNavigate();
            }
        }, 1500);
    }

    private void checkAuthAndNavigate() {
        SharedPreferences prefs = getSharedPreferences("ParkVisionPrefs", Context.MODE_PRIVATE);
        boolean isLoggedIn = prefs.getBoolean("is_logged_in", false);

        Intent intent;
        if (isLoggedIn) {
            intent = new Intent(SplashActivity.this, MainActivity.class);
        } else {
            intent = new Intent(SplashActivity.this, LoginActivity.class);
        }

        startActivity(intent);
        finish();
    }
}
