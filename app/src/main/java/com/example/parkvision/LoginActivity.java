package com.example.parkvision;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class LoginActivity extends AppCompatActivity {

    private EditText etBadgeId;
    private EditText etPin;
    private Button btnLogin;
    private View btnBiometric;
    private ImageButton btnTogglePassword;
    private boolean isPasswordVisible = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        etBadgeId = findViewById(R.id.etBadgeId);
        etPin = findViewById(R.id.etPin);
        btnLogin = findViewById(R.id.btnLogin);
        btnBiometric = findViewById(R.id.btnBiometric);
        btnTogglePassword = findViewById(R.id.btnTogglePassword);

        // Update layout translations based on preferences
        updateLanguageUI();

        // Password Show/Hide Toggle
        btnTogglePassword.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (isPasswordVisible) {
                    // Hide password
                    etPin.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_PASSWORD);
                    btnTogglePassword.setImageResource(android.R.drawable.ic_menu_view);
                } else {
                    // Show password
                    etPin.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_NORMAL);
                    btnTogglePassword.setImageResource(android.R.drawable.ic_menu_close_clear_cancel);
                }
                isPasswordVisible = !isPasswordVisible;
                // Move cursor to end of text
                etPin.setSelection(etPin.getText().length());
            }
        });

        btnLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String badge = etBadgeId.getText().toString().trim();
                String pin = etPin.getText().toString().trim();

                SharedPreferences prefs = getSharedPreferences("ParkVisionPrefs", Context.MODE_PRIVATE);
                boolean isKannada = "kn".equals(prefs.getString("app_language", "en"));

                if (badge.isEmpty() || pin.isEmpty()) {
                    String msg = isKannada ? "ದಯವಿಟ್ಟು ಅಧಿಕಾರಿ ಐಡಿ ಮತ್ತು ಪಾಸ್‌ವರ್ಡ್ ನಮೂದಿಸಿ" : "Please enter Badge ID and Password";
                    Toast.makeText(LoginActivity.this, msg, Toast.LENGTH_SHORT).show();
                    return;
                }

                // Simulate POST /login API verification
                // Save mock auth token & login state
                SharedPreferences.Editor editor = prefs.edit();
                editor.putBoolean("is_logged_in", true);
                editor.putString("badge_id", badge);
                editor.putString("jwt_token", "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.MockToken");
                editor.apply();

                String msg = isKannada ? "ಪ್ರವೇಶ ಪರಿಶೀಲಿಸಲಾಗಿದೆ. ಕಮಾಂಡ್ ಸೆಂಟರ್ ಲೋಡ್ ಆಗುತ್ತಿದೆ." : "Access Verified. Loading Command Center.";
                Toast.makeText(LoginActivity.this, msg, Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                startActivity(intent);
                finish();
            }
        });

        btnBiometric.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Simulate biometric success
                SharedPreferences prefs = getSharedPreferences("ParkVisionPrefs", Context.MODE_PRIVATE);
                boolean isKannada = "kn".equals(prefs.getString("app_language", "en"));

                SharedPreferences.Editor editor = prefs.edit();
                editor.putBoolean("is_logged_in", true);
                editor.putString("badge_id", "BTP-9482");
                editor.apply();

                String msg = isKannada ? "ಬಯೋಮೆಟ್ರಿಕ್ಸ್ ಹೊಂದಾಣಿಕೆಯಾಗಿದೆ. ಕರ್ತವ್ಯಕ್ಕೆ ಪ್ರವೇಶಿಸಲಾಗುತ್ತಿದೆ." : "Biometrics Matched. Entering Duty.";
                Toast.makeText(LoginActivity.this, msg, Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                startActivity(intent);
                finish();
            }
        });

        // Forgot password simulation
        findViewById(R.id.tvForgotPassword).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                SharedPreferences prefs = getSharedPreferences("ParkVisionPrefs", Context.MODE_PRIVATE);
                boolean isKannada = "kn".equals(prefs.getString("app_language", "en"));
                String msg = isKannada ? "ನೋಂದಾಯಿತ ಬಿಟಿಪಿ ಇಮೇಲ್‌ಗೆ ಕ್ರೆಡೆನ್ಶಿಯಲ್ಸ್ ಲಿಂಕ್ ಮರುಹೊಂದಿಕೆಯನ್ನು ಕಳುಹಿಸಲಾಗಿದೆ." : "Reset credentials link dispatched to registered BTP email.";
                Toast.makeText(LoginActivity.this, msg, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void updateLanguageUI() {
        SharedPreferences prefs = getSharedPreferences("ParkVisionPrefs", Context.MODE_PRIVATE);
        boolean isKannada = "kn".equals(prefs.getString("app_language", "en"));

        android.widget.TextView tvBrandSubtitle = findViewById(R.id.tvBrandSubtitle);
        android.widget.TextView tvOfficerIdLabel = findViewById(R.id.tvOfficerIdLabel);
        android.widget.TextView tvPasswordLabel = findViewById(R.id.tvPasswordLabel);
        android.widget.TextView tvForgotPassword = findViewById(R.id.tvForgotPassword);
        android.widget.TextView tvBiometricText = findViewById(R.id.tvBiometricText);

        if (isKannada) {
            if (tvBrandSubtitle != null) tvBrandSubtitle.setText("ಎಐ ಚಾಲಿತ ಪಾರ್ಕಿಂಗ್ ಇಂಟೆಲಿಜೆನ್ಸ್\nಸ್ಮಾರ್ಟ್ ಜಾರಿ. ಸುರಕ್ಷಿತ ರಸ್ತೆಗಳು.");
            if (tvOfficerIdLabel != null) tvOfficerIdLabel.setText("ಅಧಿಕಾರಿ ಐಡಿ");
            if (etBadgeId != null) etBadgeId.setHint("ಅಧಿಕಾರಿ ಐಡಿ ನಮೂದಿಸಿ");
            if (tvPasswordLabel != null) tvPasswordLabel.setText("ಪಾಸ್‌ವರ್ಡ್");
            if (etPin != null) etPin.setHint("ಪಾಸ್‌ವರ್ಡ್ ನಮೂದಿಸಿ");
            if (btnLogin != null) btnLogin.setText("ಲಾಗಿನ್");
            if (tvForgotPassword != null) tvForgotPassword.setText("ಪಾಸ್‌ವರ್ಡ್ ಮರೆತಿದ್ದೀರಾ?");
            if (tvBiometricText != null) tvBiometricText.setText("ಬಯೋಮೆಟ್ರಿಕ್ ಲಾಗಿನ್ ತ್ವರಿತ ಸ್ಕ್ಯಾನ್");
        } else {
            if (tvBrandSubtitle != null) tvBrandSubtitle.setText("AI Powered Parking Intelligence\nSmart Enforcement. Safer Streets.");
            if (tvOfficerIdLabel != null) tvOfficerIdLabel.setText("Officer ID");
            if (etBadgeId != null) etBadgeId.setHint("Enter Officer ID");
            if (tvPasswordLabel != null) tvPasswordLabel.setText("Password");
            if (etPin != null) etPin.setHint("Enter Password");
            if (btnLogin != null) btnLogin.setText("LOGIN");
            if (tvForgotPassword != null) tvForgotPassword.setText("Forgot Password?");
            if (tvBiometricText != null) tvBiometricText.setText("Quick Scan Biometric Login");
        }
    }
}
