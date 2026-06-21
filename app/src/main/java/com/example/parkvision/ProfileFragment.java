package com.example.parkvision;

import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.cardview.widget.CardView;
import androidx.fragment.app.Fragment;

import com.google.android.material.materialswitch.MaterialSwitch;
import org.json.JSONArray;
import org.json.JSONObject;
import android.util.Log;

public class ProfileFragment extends Fragment {

    private Button btnLogout;
    private MaterialSwitch switchNotifications;
    private MaterialSwitch switchGps;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_profile, container, false);

        btnLogout = view.findViewById(R.id.btnLogout);
        switchNotifications = view.findViewById(R.id.switchNotifications);
        switchGps = view.findViewById(R.id.switchGps);

        SharedPreferences prefs = getActivity().getSharedPreferences("ParkVisionPrefs", Context.MODE_PRIVATE);
        
        // Force and default is_dark_mode to true in preferences
        prefs.edit().putBoolean("is_dark_mode", true).apply();

        switchNotifications.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                String state = isChecked ? "Push dispatch notifications active" : "Real-time dispatch muted";
                Toast.makeText(getActivity(), state, Toast.LENGTH_SHORT).show();
            }
        });

        switchGps.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                String state = isChecked ? "Background GPS location tracking active" : "GPS localized telemetry offline";
                Toast.makeText(getActivity(), state, Toast.LENGTH_SHORT).show();
            }
        });

        // Language settings dialog trigger
        view.findViewById(R.id.btnLanguage).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                final String[] languages = {"English (EN)", "ಕನ್ನಡ (KN) - Kannada"};
                String currentLang = prefs.getString("app_language", "en");
                int checkedItem = currentLang.equals("kn") ? 1 : 0;

                new AlertDialog.Builder(getActivity(), android.R.style.Theme_DeviceDefault_Dialog_Alert)
                        .setTitle("Select App Language / ಭಾಷೆಯನ್ನು ಆಯ್ಕೆಮಾಡಿ")
                        .setSingleChoiceItems(languages, checkedItem, new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                String newLang = (which == 1) ? "kn" : "en";
                                prefs.edit().putString("app_language", newLang).apply();
                                dialog.dismiss();
                                Toast.makeText(getActivity(), "Language applied. Translating UI...", Toast.LENGTH_SHORT).show();
                                
                                // Refresh current fragment views & activity menu titles
                                updateLanguageUI(view);
                                if (getActivity() instanceof MainActivity) {
                                    MainActivity main = (MainActivity) getActivity();
                                    boolean isKannada = newLang.equals("kn");
                                    com.google.android.material.bottomnavigation.BottomNavigationView navView = main.findViewById(R.id.nav_view);
                                    if (navView != null) {
                                        navView.getMenu().findItem(R.id.navigation_home).setTitle(isKannada ? "ಮುಖಪುಟ" : "Home");
                                        navView.getMenu().findItem(R.id.navigation_assignments).setTitle(isKannada ? "ನಿಯೋಜನೆಗಳು" : "Assignments");
                                        navView.getMenu().findItem(R.id.navigation_map).setTitle(isKannada ? "ನಕ್ಷೆ" : "Map");
                                        navView.getMenu().findItem(R.id.navigation_performance).setTitle(isKannada ? "ಕಾರ್ಯಕ್ಷಮತೆ" : "Performance");
                                        navView.getMenu().findItem(R.id.navigation_profile).setTitle(isKannada ? "ಪ್ರೊಫೈಲ್" : "Profile");
                                    }
                                }
                            }
                        })
                        .setNegativeButton("Cancel", null)
                        .show();
            }
        });

        btnLogout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Clear session SharedPreferences
                SharedPreferences.Editor editor = prefs.edit();
                editor.putBoolean("is_logged_in", false);
                editor.putString("badge_id", "");
                editor.apply();

                Toast.makeText(getActivity(), "Shift Ended. Logging Out...", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(getActivity(), LoginActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                getActivity().finish();
            }
        });

        // Initialize display and styling state
        updateLanguageUI(view);
        updateThemeUI(view);

        String badgeId = prefs.getString("last_badge_id", "BTP-9482");
        loadOfficerProfile(view, badgeId);

        return view;
    }

    private void updateLanguageUI(View view) {
        if (getActivity() == null) return;
        SharedPreferences prefs = getActivity().getSharedPreferences("ParkVisionPrefs", Context.MODE_PRIVATE);
        boolean isKannada = "kn".equals(prefs.getString("app_language", "en"));

        TextView tvProfileTitle = view.findViewById(R.id.tvProfileTitle);
        TextView tvProfileOfficerName = view.findViewById(R.id.tvProfileOfficerName);
        TextView tvProfileOfficerId = view.findViewById(R.id.tvProfileOfficerId);
        TextView tvProfileOfficerSub = view.findViewById(R.id.tvProfileOfficerSub);
        TextView tvCurrentStatusLabel = view.findViewById(R.id.tvCurrentStatusLabel);
        TextView tvCurrentStatusBadge = view.findViewById(R.id.tvCurrentStatusBadge);
        TextView tvPreferencesTitle = view.findViewById(R.id.tvPreferencesTitle);
        TextView tvPushNotificationsLabel = view.findViewById(R.id.tvPushNotificationsLabel);
        TextView tvBackgroundGpsLabel = view.findViewById(R.id.tvBackgroundGpsLabel);
        TextView tvLanguageLabel = view.findViewById(R.id.tvLanguageLabel);
        TextView tvLanguageSelected = view.findViewById(R.id.tvLanguageSelected);
        Button btnLogout = view.findViewById(R.id.btnLogout);

        if (isKannada) {
            if (tvProfileTitle != null) tvProfileTitle.setText("ಪ್ರೊಫೈಲ್");
            if (tvProfileOfficerName != null) tvProfileOfficerName.setText("ಅಧಿಕಾರಿ ಅರ್ಜುನ್");
            if (tvProfileOfficerId != null) tvProfileOfficerId.setText("ಐಡಿ: OFF101");
            if (tvProfileOfficerSub != null) tvProfileOfficerSub.setText("ಸಹಾಯಕ ಸಬ್ ಇನ್ಸ್ಪೆಕ್ಟರ್\nಕೋರಮಂಗಲ ಟ್ರಾಫಿಕ್ ಪೊಲೀಸ್ ಠಾಣೆ");
            if (tvCurrentStatusLabel != null) tvCurrentStatusLabel.setText("ಪ್ರಸ್ತುತ ಸ್ಥಿತಿ");
            if (tvCurrentStatusBadge != null) tvCurrentStatusBadge.setText("ಲಭ್ಯವಿದೆ");
            if (tvPreferencesTitle != null) tvPreferencesTitle.setText("ಆದ್ಯತೆಗಳ ಸೆಟ್ಟಿಂಗ್‌ಗಳು");
            if (tvPushNotificationsLabel != null) tvPushNotificationsLabel.setText("ಪುಶ್ ಅಲರ್ಟ್ ಅಧಿಸೂಚನೆಗಳು");
            if (tvBackgroundGpsLabel != null) tvBackgroundGpsLabel.setText("ಹಿನ್ನೆಲೆ ಜಿಪಿಎಸ್ ಸ್ಥಳ");
            if (tvLanguageLabel != null) tvLanguageLabel.setText("ಅಪ್ಲಿಕೇಶನ್ ಪ್ರದರ್ಶನ ಭಾಷೆ");
            if (tvLanguageSelected != null) tvLanguageSelected.setText("ಕನ್ನಡ (KN)  ›");
            if (btnLogout != null) btnLogout.setText("ಲಾಗ್ ಔಟ್ ಮತ್ತು ಶಿಫ್ಟ್ ಅಂತ್ಯ");
        } else {
            if (tvProfileTitle != null) tvProfileTitle.setText("Profile");
            if (tvProfileOfficerName != null) tvProfileOfficerName.setText("Officer Arjun");
            if (tvProfileOfficerId != null) tvProfileOfficerId.setText("ID: OFF101");
            if (tvProfileOfficerSub != null) tvProfileOfficerSub.setText("Assistant Sub Inspector\nKoramangala Traffic Police Station");
            if (tvCurrentStatusLabel != null) tvCurrentStatusLabel.setText("Current Status");
            if (tvCurrentStatusBadge != null) tvCurrentStatusBadge.setText("AVAILABLE");
            if (tvPreferencesTitle != null) tvPreferencesTitle.setText("Preferences Settings");
            if (tvPushNotificationsLabel != null) tvPushNotificationsLabel.setText("Push Alert Notifications");
            if (tvBackgroundGpsLabel != null) tvBackgroundGpsLabel.setText("Background GPS Location");
            if (tvLanguageLabel != null) tvLanguageLabel.setText("App Display Language");
            if (tvLanguageSelected != null) tvLanguageSelected.setText("English (EN)  ›");
            if (btnLogout != null) btnLogout.setText("Logout & End Shift");
        }
    }

    private void updateThemeUI(View view) {
        if (getActivity() == null) return;
        boolean isDark = true; // Lock to premium dark theme permanently

        View scrollView = view.findViewById(R.id.scrollViewProfile);
        CardView cardHeader = view.findViewById(R.id.cardProfileHeader);
        CardView cardStatus = view.findViewById(R.id.cardCurrentStatus);
        CardView cardPrefs = view.findViewById(R.id.cardPreferences);

        TextView tvProfileTitle = view.findViewById(R.id.tvProfileTitle);
        TextView tvProfileOfficerName = view.findViewById(R.id.tvProfileOfficerName);
        TextView tvProfileOfficerSub = view.findViewById(R.id.tvProfileOfficerSub);
        TextView tvCurrentStatusLabel = view.findViewById(R.id.tvCurrentStatusLabel);
        TextView tvPreferencesTitle = view.findViewById(R.id.tvPreferencesTitle);
        TextView tvPushNotificationsLabel = view.findViewById(R.id.tvPushNotificationsLabel);
        TextView tvBackgroundGpsLabel = view.findViewById(R.id.tvBackgroundGpsLabel);
        TextView tvLanguageLabel = view.findViewById(R.id.tvLanguageLabel);

        int bgColor = isDark ? Color.parseColor("#030712") : Color.parseColor("#F3F4F6");
        int cardColor = isDark ? Color.parseColor("#0B1528") : Color.parseColor("#FFFFFF");
        int textColor = isDark ? Color.WHITE : Color.parseColor("#111827");
        int subtitleColor = isDark ? Color.parseColor("#9CA3AF") : Color.parseColor("#4B5563");

        if (scrollView != null) scrollView.setBackgroundColor(bgColor);
        if (cardHeader != null) cardHeader.setCardBackgroundColor(cardColor);
        if (cardStatus != null) cardStatus.setCardBackgroundColor(cardColor);
        if (cardPrefs != null) cardPrefs.setCardBackgroundColor(cardColor);

        if (tvProfileTitle != null) tvProfileTitle.setTextColor(textColor);
        if (tvProfileOfficerName != null) tvProfileOfficerName.setTextColor(textColor);
        if (tvProfileOfficerSub != null) tvProfileOfficerSub.setTextColor(subtitleColor);
        if (tvCurrentStatusLabel != null) tvCurrentStatusLabel.setTextColor(textColor);
        if (tvPreferencesTitle != null) tvPreferencesTitle.setTextColor(textColor);
        if (tvPushNotificationsLabel != null) tvPushNotificationsLabel.setTextColor(textColor);
        if (tvBackgroundGpsLabel != null) tvBackgroundGpsLabel.setTextColor(textColor);
        if (tvLanguageLabel != null) tvLanguageLabel.setTextColor(textColor);
    }

    private void loadOfficerProfile(final View view, final String badgeId) {
        if (getActivity() == null) return;
        
        NetworkClient.getInstance().getOfficers(new NetworkClient.ApiCallback() {
            @Override
            public void onSuccess(String response) {
                try {
                    JSONArray arr = new JSONArray(response);
                    for (int i = 0; i < arr.length(); i++) {
                        JSONObject obj = arr.getJSONObject(i);
                        String dbBadgeId = obj.getString("badge_id");
                        if (badgeId.equalsIgnoreCase(dbBadgeId)) {
                            String name = obj.getString("name");
                            String rank = obj.getString("rank");
                            String station = obj.getString("station");
                            String status = obj.getString("status");
                            
                            // Bind to UI
                            TextView tvProfileOfficerName = view.findViewById(R.id.tvProfileOfficerName);
                            TextView tvProfileOfficerId = view.findViewById(R.id.tvProfileOfficerId);
                            TextView tvProfileOfficerSub = view.findViewById(R.id.tvProfileOfficerSub);
                            TextView tvCurrentStatusBadge = view.findViewById(R.id.tvCurrentStatusBadge);
                            
                            android.content.SharedPreferences prefs = getActivity().getSharedPreferences("ParkVisionPrefs", Context.MODE_PRIVATE);
                            boolean isKannada = "kn".equals(prefs.getString("app_language", "en"));
                            
                            if (tvProfileOfficerName != null) {
                                tvProfileOfficerName.setText(isKannada ? "ಅಧಿಕಾರಿ " + TranslationUtils.translate(name, true) : "Officer " + name);
                            }
                            if (tvProfileOfficerId != null) {
                                tvProfileOfficerId.setText((isKannada ? "ಐಡಿ: " : "ID: ") + badgeId);
                            }
                            if (tvProfileOfficerSub != null) {
                                String displayRank = isKannada ? TranslationUtils.translate(rank, true) : rank;
                                String displayStation = isKannada ? TranslationUtils.translate(station, true) : station;
                                tvProfileOfficerSub.setText(displayRank + "\n" + displayStation);
                            }
                            if (tvCurrentStatusBadge != null) {
                                String localizedStatus = status;
                                if ("Available".equalsIgnoreCase(status)) {
                                    localizedStatus = isKannada ? "ಲಭ್ಯವಿದೆ" : "AVAILABLE";
                                } else if ("Off Duty".equalsIgnoreCase(status)) {
                                    localizedStatus = isKannada ? "ಕರ್ತವ್ಯದಿಂದ ಹೊರಗೆ" : "OFF DUTY";
                                } else if ("Busy".equalsIgnoreCase(status)) {
                                    localizedStatus = isKannada ? "ನಿರತ" : "BUSY";
                                }
                                tvCurrentStatusBadge.setText(localizedStatus);
                            }
                            break;
                        }
                    }
                } catch (Exception e) {
                    Log.e("ProfileFragment", "Error parsing officers: " + e.getMessage());
                }
            }

            @Override
            public void onFailure(String error) {
                Log.e("ProfileFragment", "Failed to fetch profile: " + error);
            }
        });
    }
}
