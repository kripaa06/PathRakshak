package com.example.parkvision;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SwitchCompat;
import androidx.biometric.BiometricManager;
import androidx.biometric.BiometricPrompt;
import androidx.core.content.ContextCompat;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.Executor;

public class LoginActivity extends AppCompatActivity {

    private static final String TAG = "LoginActivity";
    private static final String PREFS_NAME = "ParkVisionPrefs";
    private static final String KEY_LAST_BADGE_ID = "last_badge_id";
    private static final String KEY_BIOMETRICS_BOUND = "biometrics_bound_";

    private EditText etBadgeId;
    private EditText etPin;
    private Button btnLogin;
    private View btnBiometric;

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;
    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        // Initialize SharedPreferences
        prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);

        // Get Firebase instances (globally initialized in ParkVisionApplication)
        try {
            mAuth = FirebaseAuth.getInstance();
            db = FirebaseFirestore.getInstance();
        } catch (Exception e) {
            Log.e(TAG, "Firebase instances initialization failed: " + e.getMessage());
        }

        etBadgeId = findViewById(R.id.etBadgeId);
        etPin = findViewById(R.id.etPin);
        btnLogin = findViewById(R.id.btnLogin);
        btnBiometric = findViewById(R.id.btnBiometric);

        // Autofill last logged in Badge ID
        String lastBadge = prefs.getString(KEY_LAST_BADGE_ID, "");
        if (!lastBadge.isEmpty()) {
            etBadgeId.setText(lastBadge);
        }

        // Direct Login Button Listener
        btnLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                final String badge = etBadgeId.getText().toString().trim();
                final String pinOrPassword = etPin.getText().toString().trim();

                if (badge.isEmpty() || pinOrPassword.isEmpty()) {
                    Toast.makeText(LoginActivity.this, "Please enter Badge ID and Passcode PIN", Toast.LENGTH_SHORT).show();
                    return;
                }

                // If Firebase Auth is not initialized properly, use local bypass for testing
                if (mAuth == null || db == null) {
                    performLocalBypass(badge);
                    return;
                }

                String email = badge.toLowerCase() + "@parkvision.com";
                btnLogin.setEnabled(false);
                btnLogin.setText("Verifying...");

                mAuth.signInWithEmailAndPassword(email, pinOrPassword)
                        .addOnCompleteListener(LoginActivity.this, new OnCompleteListener<AuthResult>() {
                            @Override
                            public void onComplete(@NonNull Task<AuthResult> task) {
                                if (task.isSuccessful()) {
                                    FirebaseUser user = mAuth.getCurrentUser();
                                    if (user != null) {
                                        user.getIdToken(true).addOnCompleteListener(new OnCompleteListener<com.google.firebase.auth.GetTokenResult>() {
                                            @Override
                                            public void onComplete(@NonNull Task<com.google.firebase.auth.GetTokenResult> tokenTask) {
                                                if (tokenTask.isSuccessful() && tokenTask.getResult() != null) {
                                                    String token = tokenTask.getResult().getToken();
                                                    NetworkClient.getInstance().setFirebaseIdToken(token);
                                                }
                                                checkOfficerStatus(badge);
                                            }
                                        });
                                    } else {
                                        checkOfficerStatus(badge);
                                    }
                                } else {
                                    btnLogin.setEnabled(true);
                                    btnLogin.setText("Login");
                                    Log.e(TAG, "Login failed: ", task.getException());
                                    
                                    // Try local bypass if authentication failed (demo mode support)
                                    showBypassDialog(badge, pinOrPassword, task.getException().getMessage());
                                }
                            }
                        });
            }
        });

        // Biometric Button Listener
        btnBiometric.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String badge = etBadgeId.getText().toString().trim();
                if (badge.isEmpty()) {
                    badge = prefs.getString(KEY_LAST_BADGE_ID, "");
                }

                if (badge.isEmpty()) {
                    Toast.makeText(LoginActivity.this, "Please enter your Badge ID first to scan biometrics", Toast.LENGTH_LONG).show();
                    return;
                }

                boolean bound = prefs.getBoolean(KEY_BIOMETRICS_BOUND + badge.toUpperCase(), false);
                if (!bound) {
                    Toast.makeText(LoginActivity.this, "Biometrics are not set up for this Badge ID. Please log in with password first.", Toast.LENGTH_LONG).show();
                    return;
                }

                authenticateBiometric(badge);
            }
        });
    }

    private void checkOfficerStatus(final String badgeId) {
        db.collection("officers").document(badgeId.toUpperCase())
                .get()
                .addOnCompleteListener(new OnCompleteListener<DocumentSnapshot>() {
                    @Override
                    public void onComplete(@NonNull Task<DocumentSnapshot> task) {
                        btnLogin.setEnabled(true);
                        btnLogin.setText("Login");

                        if (task.isSuccessful() && task.getResult() != null && task.getResult().exists()) {
                            DocumentSnapshot doc = task.getResult();
                            Boolean isFirst = doc.getBoolean("isFirstLogin");
                            if (isFirst != null && isFirst) {
                                showPINSetupDialog(badgeId);
                            } else {
                                navigateToMain(badgeId);
                            }
                        } else {
                            // If the document doesn't exist, create it as the first login
                            showPINSetupDialog(badgeId);
                        }
                    }
                });
    }

    private void showPINSetupDialog(final String badgeId) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        LayoutInflater inflater = getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.dialog_pin_setup, null);
        builder.setView(dialogView);
        builder.setCancelable(false);

        final EditText etNewPin = dialogView.findViewById(R.id.etNewPin);
        final EditText etConfirmPin = dialogView.findViewById(R.id.etConfirmPin);
        final SwitchCompat switchBiometrics = dialogView.findViewById(R.id.switchBiometrics);
        Button btnPinCancel = dialogView.findViewById(R.id.btnPinCancel);
        Button btnPinSubmit = dialogView.findViewById(R.id.btnPinSubmit);

        final AlertDialog dialog = builder.create();

        btnPinCancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
                if (mAuth != null) {
                    mAuth.signOut();
                }
            }
        });

        btnPinSubmit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String pin = etNewPin.getText().toString().trim();
                String confirm = etConfirmPin.getText().toString().trim();

                if (pin.length() != 4 || confirm.length() != 4) {
                    Toast.makeText(LoginActivity.this, "PIN must be exactly 4 digits", Toast.LENGTH_SHORT).show();
                    return;
                }

                if (!pin.equals(confirm)) {
                    Toast.makeText(LoginActivity.this, "PINs do not match", Toast.LENGTH_SHORT).show();
                    return;
                }

                dialog.dismiss();
                saveOfficerProfileConfig(badgeId, pin, switchBiometrics.isChecked());
            }
        });

        dialog.show();
    }

    private void saveOfficerProfileConfig(final String badgeId, final String pin, final boolean bindBiometrics) {
        FirebaseUser user = mAuth != null ? mAuth.getCurrentUser() : null;
        if (user != null) {
            // 1. Update Firebase Auth Password to the new 4-digit PIN
            user.updatePassword(pin).addOnCompleteListener(new OnCompleteListener<Void>() {
                @Override
                public void onComplete(@NonNull Task<Void> task) {
                    if (task.isSuccessful()) {
                        Log.d(TAG, "Firebase Auth password updated to PIN successfully.");
                    } else {
                        Log.e(TAG, "Failed to update Auth password: " + task.getException().getMessage());
                    }
                    
                    // 2. Sync to Firestore
                    Map<String, Object> data = new HashMap<>();
                    data.put("badgeId", badgeId.toUpperCase());
                    data.put("customPin", pin);
                    data.put("isFirstLogin", false);
                    data.put("biometricsBound", bindBiometrics);
                    
                    db.collection("officers").document(badgeId.toUpperCase())
                            .set(data, SetOptions.merge())
                            .addOnCompleteListener(new OnCompleteListener<Void>() {
                                @Override
                                public void onComplete(@NonNull Task<Void> dbTask) {
                                    // 3. Save local preference status
                                    SharedPreferences.Editor editor = prefs.edit();
                                    editor.putString(KEY_LAST_BADGE_ID, badgeId.toUpperCase());
                                    editor.putBoolean(KEY_BIOMETRICS_BOUND + badgeId.toUpperCase(), bindBiometrics);
                                    editor.apply();

                                    Toast.makeText(LoginActivity.this, "Profile Setup Complete. Entering Duty.", Toast.LENGTH_LONG).show();
                                    navigateToMain(badgeId);
                                }
                            });
                }
            });
        } else {
            // Local fallback if no auth session
            SharedPreferences.Editor editor = prefs.edit();
            editor.putString(KEY_LAST_BADGE_ID, badgeId.toUpperCase());
            editor.putBoolean(KEY_BIOMETRICS_BOUND + badgeId.toUpperCase(), bindBiometrics);
            editor.apply();
            navigateToMain(badgeId);
        }
    }

    private void authenticateBiometric(final String badgeId) {
        BiometricManager biometricManager = BiometricManager.from(this);
        switch (biometricManager.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG)) {
            case BiometricManager.BIOMETRIC_SUCCESS:
                break;
            default:
                Toast.makeText(this, "Biometrics scanning is unavailable on this device", Toast.LENGTH_LONG).show();
                return;
        }

        Executor executor = ContextCompat.getMainExecutor(this);
        BiometricPrompt biometricPrompt = new BiometricPrompt(LoginActivity.this, executor,
                new BiometricPrompt.AuthenticationCallback() {
                    @Override
                    public void onAuthenticationError(int errorCode, @NonNull CharSequence errString) {
                        super.onAuthenticationError(errorCode, errString);
                        Toast.makeText(getApplicationContext(), "Authentication error: " + errString, Toast.LENGTH_SHORT).show();
                    }

                    @Override
                    public void onAuthenticationSucceeded(@NonNull BiometricPrompt.AuthenticationResult result) {
                        super.onAuthenticationSucceeded(result);
                        Toast.makeText(getApplicationContext(), "Biometric verified successfully!", Toast.LENGTH_SHORT).show();
                        navigateToMain(badgeId);
                    }

                    @Override
                    public void onAuthenticationFailed() {
                        super.onAuthenticationFailed();
                        Toast.makeText(getApplicationContext(), "Biometrics verification failed", Toast.LENGTH_SHORT).show();
                    }
                });

        BiometricPrompt.PromptInfo promptInfo = new BiometricPrompt.PromptInfo.Builder()
                .setTitle("Biometric Verification")
                .setSubtitle("Confirm identity to enter dispatcher duty")
                .setNegativeButtonText("Use PIN Password")
                .build();

        biometricPrompt.authenticate(promptInfo);
    }

    private void navigateToMain(String badgeId) {
        // Save last logged in badge ID
        SharedPreferences.Editor editor = prefs.edit();
        editor.putString(KEY_LAST_BADGE_ID, badgeId.toUpperCase());
        editor.apply();

        Intent intent = new Intent(LoginActivity.this, MainActivity.class);
        intent.putExtra("badge_id", badgeId.toUpperCase());
        startActivity(intent);
        finish();
    }

    private void performLocalBypass(String badge) {
        Toast.makeText(LoginActivity.this, "Firebase Connection Failed. Running in Local Mode.", Toast.LENGTH_LONG).show();
        navigateToMain(badge);
    }

    private void showBypassDialog(final String badge, final String pin, String error) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Firebase Account Authentication");
        builder.setMessage("Error authenticating '" + badge + "': " + error + "\n\nWould you like to bypass and enter Demo Mode?");
        builder.setPositiveButton("Bypass (Demo Mode)", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                performLocalBypass(badge);
            }
        });
        builder.setNegativeButton("Retry", null);
        builder.show();
    }
}
