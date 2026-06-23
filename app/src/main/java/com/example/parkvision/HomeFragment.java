package com.example.parkvision;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.cardview.widget.CardView;
import androidx.fragment.app.Fragment;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.Calendar;

public class HomeFragment extends Fragment {

    private MainActivity mainActivity;
    private CardView cardAIAlert;
    private Button btnHomeAccept;
    private TextView tvGreeting;

    // Duty Toggle elements
    private TextView btnStatusOffDuty;
    private TextView btnStatusAvailable;

    // Performance Stats Views
    private TextView tvStatsResolved;
    private TextView tvCompletedCount;
    private TextView tvStatsReliability;
    private TextView tvStatsResponse;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);
        mainActivity = (MainActivity) getActivity();

        cardAIAlert = view.findViewById(R.id.cardAIAlert);
        btnHomeAccept = view.findViewById(R.id.btnHomeAccept);
        tvGreeting = view.findViewById(R.id.tvGreeting);

        btnStatusOffDuty = view.findViewById(R.id.btnStatusOffDuty);
        btnStatusAvailable = view.findViewById(R.id.btnStatusAvailable);

        tvStatsResolved = view.findViewById(R.id.tvStatsResolved);
        tvCompletedCount = view.findViewById(R.id.tvCompletedCount);
        tvStatsReliability = view.findViewById(R.id.tvStatsReliability);
        tvStatsResponse = view.findViewById(R.id.tvStatsResponse);

        // 1. Dynamic Greeting based on Local System Clock Time (handled by updateLanguageUI)

        // 2. Custom Duty Toggle Switch clicks (OFF DUTY / AVAILABLE)
        btnStatusOffDuty.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                updateDutyStatus("OFF DUTY");
            }
        });

        btnStatusAvailable.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                updateDutyStatus("AVAILABLE");
            }
        });

        // 3. Officer Avatar click launches Profile Fragment / Tab
        view.findViewById(R.id.cardAvatar).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mainActivity.navigateToTab(R.id.navigation_profile);
            }
        });

        // 4. Notification Bell click launches Notification Center (Screen 15)
        View btnNotificationBell = view.findViewById(R.id.btnNotificationBell);
        if (btnNotificationBell != null) {
            btnNotificationBell.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent intent = new Intent(getActivity(), NotificationActivity.class);
                    startActivity(intent);
                }
            });
        }


        // View Mission Accept Deploy
        btnHomeAccept.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mainActivity.navigateToTab(R.id.navigation_assignments);
            }
        });

        // Bind Quick Actions
        view.findViewById(R.id.actionCurrentMission).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mainActivity.navigateToTab(R.id.navigation_assignments);
            }
        });

        view.findViewById(R.id.actionNearbyHotspots).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mainActivity.navigateToTab(R.id.navigation_map);
            }
        });

        view.findViewById(R.id.actionPerformance).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mainActivity.navigateToTab(R.id.navigation_performance);
            }
        });

        view.findViewById(R.id.actionHistory).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mainActivity.navigateToTab(R.id.navigation_assignments);
            }
        });

        // Load stats
        loadDatabaseData();

        // Apply language and theme
        updateLanguageUI(view);
        updateThemeUI(view);

        return view;
    }

    private void updateLanguageUI(View view) {
        if (getContext() == null || getActivity() == null) return;
        SharedPreferences prefs = getActivity().getSharedPreferences("ParkVisionPrefs", Context.MODE_PRIVATE);
        boolean isKannada = "kn".equals(prefs.getString("app_language", "en"));
        String badgeId = prefs.getString("last_badge_id", "BTP-9482");
        String name = prefs.getString("current_officer_name", "");
        String role = prefs.getString("current_officer_role", "");

        TextView tvBrandTitle = view.findViewById(R.id.tvBrandTitle);
        TextView tvDutyStatusLabel = view.findViewById(R.id.tvDutyStatusLabel);
        TextView tvOfficerName = view.findViewById(R.id.tvOfficerName);
        TextView tvOfficerSubtext = view.findViewById(R.id.tvOfficerSubtext);
        TextView tvAlertHeader = view.findViewById(R.id.tvAlertHeader);
        TextView tvAlertLocationLabel = view.findViewById(R.id.tvAlertLocationLabel);
        TextView tvAlertSeverityLabel = view.findViewById(R.id.tvAlertSeverityLabel);
        TextView tvTodayOverviewLabel = view.findViewById(R.id.tvTodayOverviewLabel);
        TextView tvViewAllOverview = null;
        
        TextView tvStatsLabel1 = view.findViewById(R.id.tvStatsLabel1);
        TextView tvStatsTime1 = view.findViewById(R.id.tvStatsTime1);
        TextView tvStatsLabel2 = view.findViewById(R.id.tvStatsLabel2);
        TextView tvStatsTime2 = view.findViewById(R.id.tvStatsTime2);
        TextView tvStatsLabel3 = view.findViewById(R.id.tvStatsLabel3);
        TextView tvStatsTime3 = view.findViewById(R.id.tvStatsTime3);
        TextView tvStatsLabel4 = view.findViewById(R.id.tvStatsLabel4);
        TextView tvStatsTime4 = view.findViewById(R.id.tvStatsTime4);

        TextView tvQuickActionsLabel = view.findViewById(R.id.tvQuickActionsLabel);
        TextView tvQuickAction1 = view.findViewById(R.id.tvQuickAction1);
        TextView tvQuickAction2 = view.findViewById(R.id.tvQuickAction2);
        TextView tvQuickAction3 = view.findViewById(R.id.tvQuickAction3);
        TextView tvQuickAction4 = view.findViewById(R.id.tvQuickAction4);

        TextView tvAIInsightsTitle = null;
        TextView tvAIInsightsDesc = null;
        
        int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        String greeting;

        if (isKannada) {
            if (hour >= 0 && hour < 12) greeting = "ಶುಭೋದಯ,";
            else if (hour >= 12 && hour < 17) greeting = "ಶುಭ ಅಪರಾಹ್ನ,";
            else if (hour >= 17 && hour < 22) greeting = "ಶುಭ ಸಂಜೆ,";
            else greeting = "ಶುಭ ರಾತ್ರಿ,";

            if (!name.isEmpty()) {
                if (tvOfficerName != null) tvOfficerName.setText("ಅಧಿಕಾರಿ " + TranslationUtils.translate(name, true));
                if (tvOfficerSubtext != null) {
                    String displayRole = TranslationUtils.translate(role, true);
                    tvOfficerSubtext.setText("ಐಡಿ: " + badgeId + " • " + displayRole);
                }
            } else {
                if (tvOfficerName != null) tvOfficerName.setText("ಲೋಡ್ ಮಾಡಲಾಗುತ್ತಿದೆ...");
                if (tvOfficerSubtext != null) tvOfficerSubtext.setText("ಐಡಿ: " + badgeId);
            }
            if (tvAlertHeader != null) tvAlertHeader.setText("AI ಶಿಫಾರಸು");
            if (tvAlertLocationLabel != null) tvAlertLocationLabel.setText("ಗಂಭೀರ ಹಾಟ್‌ಸ್ಪಾಟ್ ಪತ್ತೆಯಾಗಿದೆ");
            if (tvAlertSeverityLabel != null) tvAlertSeverityLabel.setText("ತೀವ್ರತೆಯ ಸ್ಕೋರ್");
            if (btnHomeAccept != null) btnHomeAccept.setText("ಮಿಷನ್ ವೀಕ್ಷಿಸಿ");
            if (tvTodayOverviewLabel != null) tvTodayOverviewLabel.setText("ಇಂದಿನ ಅವಲೋಕನ");
            if (tvViewAllOverview != null) tvViewAllOverview.setText("ಎಲ್ಲವನ್ನೂ ನೋಡಿ");
            
            if (tvStatsLabel1 != null) tvStatsLabel1.setText("ನಿಯೋಜನೆಗಳು");
            if (tvStatsTime1 != null) tvStatsTime1.setText("ಇಂದು");
            if (tvStatsLabel2 != null) tvStatsLabel2.setText("ಪೂರ್ಣಗೊಂಡಿದೆ");
            if (tvStatsTime2 != null) tvStatsTime2.setText("ಇಂದು");
            if (tvStatsLabel3 != null) tvStatsLabel3.setText("ವಿಶ್ವಾಸಾರ್ಹತೆ");
            if (tvStatsTime3 != null) tvStatsTime3.setText("ಇಂದು");
            if (tvStatsLabel4 != null) tvStatsLabel4.setText("ಪ್ರತಿಕ್ರಿಯೆ ಸಮಯ");
            if (tvStatsTime4 != null) tvStatsTime4.setText("ಇಂದು");

            if (tvQuickActionsLabel != null) tvQuickActionsLabel.setText("ತ್ವರಿತ ಕ್ರಮಗಳು");
            if (tvQuickAction1 != null) tvQuickAction1.setText("ಪ್ರಸ್ತುತ ಮಿಷನ್");
            if (tvQuickAction2 != null) tvQuickAction2.setText("ಹತ್ತಿರದ ಹಾಟ್‌ಸ್ಪಾಟ್‌ಗಳು");
            if (tvQuickAction3 != null) tvQuickAction3.setText("ಕಾರ್ಯಕ್ಷಮತೆ");
            if (tvQuickAction4 != null) tvQuickAction4.setText("ಇತಿಹಾಸ");

            if (tvAIInsightsTitle != null) tvAIInsightsTitle.setText("AI ಒಳನೋಟಗಳ ಪೋರ್ಟಲ್ ವೀಕ್ಷಿಸಿ");
            if (tvAIInsightsDesc != null) tvAIInsightsDesc.setText("ಗರಿಷ್ಠ ಉಲ್ಲಂಘನೆಯ ಸಮಯ ಮತ್ತು ವಾಹನ ಅಪಾಯದ ಅಂಕಿಅಂಶಗಳನ್ನು ವಿಶ್ಲೇಷಿಸಿ.");
        } else {
            if (hour >= 0 && hour < 12) greeting = "Good Morning,";
            else if (hour >= 12 && hour < 17) greeting = "Good Afternoon,";
            else if (hour >= 17 && hour < 22) greeting = "Good Evening,";
            else greeting = "Good Night,";

            if (!name.isEmpty()) {
                if (tvOfficerName != null) tvOfficerName.setText("Officer " + name);
                if (tvOfficerSubtext != null) {
                    tvOfficerSubtext.setText("ID: " + badgeId + " • " + role);
                }
            } else {
                if (tvOfficerName != null) tvOfficerName.setText("Loading...");
                if (tvOfficerSubtext != null) tvOfficerSubtext.setText("ID: " + badgeId);
            }
            if (tvAlertHeader != null) tvAlertHeader.setText("AI RECOMMENDATION");
            if (tvAlertLocationLabel != null) tvAlertLocationLabel.setText("Critical hotspot detected");
            if (tvAlertSeverityLabel != null) tvAlertSeverityLabel.setText("Severity Score");
            if (btnHomeAccept != null) btnHomeAccept.setText("View Mission");
            if (tvTodayOverviewLabel != null) tvTodayOverviewLabel.setText("Today Overview");
            if (tvViewAllOverview != null) tvViewAllOverview.setText("View All");
            
            if (tvStatsLabel1 != null) tvStatsLabel1.setText("Assignments");
            if (tvStatsTime1 != null) tvStatsTime1.setText("Today");
            if (tvStatsLabel2 != null) tvStatsLabel2.setText("Completed");
            if (tvStatsTime2 != null) tvStatsTime2.setText("Today");
            if (tvStatsLabel3 != null) tvStatsLabel3.setText("Reliability");
            if (tvStatsTime3 != null) tvStatsTime3.setText("Today");
            if (tvStatsLabel4 != null) tvStatsLabel4.setText("Response Time");
            if (tvStatsTime4 != null) tvStatsTime4.setText("Today");

            if (tvQuickActionsLabel != null) tvQuickActionsLabel.setText("Quick Actions");
            if (tvQuickAction1 != null) tvQuickAction1.setText("Current Mission");
            if (tvQuickAction2 != null) tvQuickAction2.setText("Nearby Hotspots");
            if (tvQuickAction3 != null) tvQuickAction3.setText("Performance");
            if (tvQuickAction4 != null) tvQuickAction4.setText("History");

            if (tvAIInsightsTitle != null) tvAIInsightsTitle.setText("View AI Insights Portal");
            if (tvAIInsightsDesc != null) tvAIInsightsDesc.setText("Analyze peak violation hours and vehicle risk statistics.");
        }

        if (tvBrandTitle != null) tvBrandTitle.setText(isKannada ? "ಪಥರಕ್ಷಕ" : "PathRakshak");
        if (tvDutyStatusLabel != null) {
            boolean isOnDuty = mainActivity.isOnDuty();
            String dutyText = isOnDuty ? (isKannada ? "ಲಭ್ಯವಿದೆ" : "AVAILABLE") : (isKannada ? "ಕರ್ತವ್ಯದಿಂದ ಹೊರಗೆ" : "OFF DUTY");
            tvDutyStatusLabel.setText((isKannada ? "ಕರ್ತವ್ಯ ಸ್ಥಿತಿ: " : "Duty Status: ") + dutyText);
            tvDutyStatusLabel.setTextColor(isOnDuty ? getContext().getColor(R.color.green_accent) : getContext().getColor(R.color.severity_critical));
        }

        if (tvGreeting != null) tvGreeting.setText(greeting);

        // Update toggle button translations
        if (btnStatusOffDuty != null) {
            btnStatusOffDuty.setText(isKannada ? "ಕರ್ತವ್ಯದಿಂದ ಹೊರಗೆ" : "OFF DUTY");
        }
        if (btnStatusAvailable != null) {
            btnStatusAvailable.setText(isKannada ? "ಲಭ್ಯವಿದೆ" : "AVAILABLE");
        }

        // Update active assignment cards if visible
        InteractiveMapView.Hotspot active = mainActivity.getActiveAssignment();
        if (active != null) {
            TextView tvAlertLocationName = view.findViewById(R.id.tvAlertLocationName);
            TextView tvAlertSeverity = view.findViewById(R.id.tvAlertSeverity);
            TextView tvAlertOfficers = view.findViewById(R.id.tvAlertOfficers);
            
            if (tvAlertLocationName != null) {
                tvAlertLocationName.setText(TranslationUtils.translate(active.name, isKannada));
            }
            if (tvAlertSeverity != null) {
                int score = (int) (active.impactScore * 100);
                if (score == 980) score = 920;
                tvAlertSeverity.setText(String.valueOf(score));
            }
            if (tvAlertOfficers != null) {
                tvAlertOfficers.setText(isKannada ? "4 ಅಧಿಕಾರಿಗಳು ಅಗತ್ಯವಿದೆ" : "4 Officers Needed");
            }
        }
    }

    private void updateThemeUI(View view) {
        if (getActivity() == null) return;
        boolean isDark = true; // Lock to premium dark theme permanently

        View layoutRoot = view.findViewById(R.id.layoutHomeRoot);
        CardView cardAI = view.findViewById(R.id.cardAIAlert);
        CardView cardStats1 = view.findViewById(R.id.cardStats1);
        CardView cardStats2 = view.findViewById(R.id.cardStats2);
        CardView cardStats3 = view.findViewById(R.id.cardStats3);
        CardView cardStats4 = view.findViewById(R.id.cardStats4);
        CardView cardAIInsights = null;

        TextView tvOfficerName = view.findViewById(R.id.tvOfficerName);
        TextView tvTodayOverviewLabel = view.findViewById(R.id.tvTodayOverviewLabel);
        TextView tvQuickActionsLabel = view.findViewById(R.id.tvQuickActionsLabel);
        TextView tvAlertLocationName = view.findViewById(R.id.tvAlertLocationName);
        
        TextView tvStatsLabel1 = view.findViewById(R.id.tvStatsLabel1);
        TextView tvStatsLabel2 = view.findViewById(R.id.tvStatsLabel2);
        TextView tvStatsLabel3 = view.findViewById(R.id.tvStatsLabel3);
        TextView tvStatsLabel4 = view.findViewById(R.id.tvStatsLabel4);

        TextView tvQuickAction1 = view.findViewById(R.id.tvQuickAction1);
        TextView tvQuickAction2 = view.findViewById(R.id.tvQuickAction2);
        TextView tvQuickAction3 = view.findViewById(R.id.tvQuickAction3);
        TextView tvQuickAction4 = view.findViewById(R.id.tvQuickAction4);
        
        TextView tvAIInsightsTitle = null;

        int bgColor = isDark ? Color.parseColor("#030712") : Color.parseColor("#F3F4F6");
        int cardColor = isDark ? Color.parseColor("#0B1528") : Color.parseColor("#FFFFFF");
        int cardSurfaceColor = isDark ? Color.parseColor("#0F213A") : Color.parseColor("#E5E7EB");
        int textColor = isDark ? Color.WHITE : Color.parseColor("#111827");
        int secondaryTextColor = isDark ? Color.parseColor("#9CA3AF") : Color.parseColor("#4B5563");

        if (layoutRoot != null) layoutRoot.setBackgroundColor(bgColor);
        if (cardAI != null) cardAI.setCardBackgroundColor(cardColor);
        if (cardStats1 != null) cardStats1.setCardBackgroundColor(cardColor);
        if (cardStats2 != null) cardStats2.setCardBackgroundColor(cardColor);
        if (cardStats3 != null) cardStats3.setCardBackgroundColor(cardColor);
        if (cardStats4 != null) cardStats4.setCardBackgroundColor(cardColor);
        if (cardAIInsights != null) cardAIInsights.setCardBackgroundColor(cardSurfaceColor);

        if (tvOfficerName != null) tvOfficerName.setTextColor(textColor);
        if (tvTodayOverviewLabel != null) tvTodayOverviewLabel.setTextColor(textColor);
        if (tvQuickActionsLabel != null) tvQuickActionsLabel.setTextColor(textColor);
        if (tvAlertLocationName != null) tvAlertLocationName.setTextColor(textColor);

        if (tvStatsLabel1 != null) tvStatsLabel1.setTextColor(secondaryTextColor);
        if (tvStatsLabel2 != null) tvStatsLabel2.setTextColor(secondaryTextColor);
        if (tvStatsLabel3 != null) tvStatsLabel3.setTextColor(secondaryTextColor);
        if (tvStatsLabel4 != null) tvStatsLabel4.setTextColor(secondaryTextColor);

        if (tvQuickAction1 != null) tvQuickAction1.setTextColor(secondaryTextColor);
        if (tvQuickAction2 != null) tvQuickAction2.setTextColor(secondaryTextColor);
        if (tvQuickAction3 != null) tvQuickAction3.setTextColor(secondaryTextColor);
        if (tvQuickAction4 != null) tvQuickAction4.setTextColor(secondaryTextColor);

        if (tvAIInsightsTitle != null) tvAIInsightsTitle.setTextColor(textColor);
    }

    private void updateDutyStatusUI(String status) {
        if (getContext() == null || btnStatusOffDuty == null || btnStatusAvailable == null) return;

        TextView tvDutyStatusLabel = getView() != null ? getView().findViewById(R.id.tvDutyStatusLabel) : null;
        SharedPreferences prefs = getContext().getSharedPreferences("ParkVisionPrefs", Context.MODE_PRIVATE);
        boolean isKannada = "kn".equals(prefs.getString("app_language", "en"));

        if ("AVAILABLE".equalsIgnoreCase(status) || "Available".equalsIgnoreCase(status)) {
            btnStatusAvailable.setBackground(getContext().getDrawable(R.drawable.bg_segmented_selected_green));
            btnStatusAvailable.setTextColor(Color.WHITE);
            btnStatusOffDuty.setBackground(null);
            btnStatusOffDuty.setTextColor(getContext().getColor(R.color.text_dim));
            if (tvDutyStatusLabel != null) {
                tvDutyStatusLabel.setText(isKannada ? "ಕರ್ತವ್ಯ ಸ್ಥಿತಿ: ಲಭ್ಯವಿದೆ" : "Duty Status: AVAILABLE");
                tvDutyStatusLabel.setTextColor(getContext().getColor(R.color.green_accent));
            }
        } else if ("BUSY".equalsIgnoreCase(status) || "Busy".equalsIgnoreCase(status)) {
            btnStatusAvailable.setBackground(getContext().getDrawable(R.drawable.bg_segmented_selected_green));
            btnStatusAvailable.setTextColor(Color.WHITE);
            btnStatusOffDuty.setBackground(null);
            btnStatusOffDuty.setTextColor(getContext().getColor(R.color.text_dim));
            if (tvDutyStatusLabel != null) {
                tvDutyStatusLabel.setText(isKannada ? "ಕರ್ತವ್ಯ ಸ್ಥಿತಿ: ನಿರತ" : "Duty Status: BUSY");
                tvDutyStatusLabel.setTextColor(getContext().getColor(R.color.accent_cyan));
            }
        } else {
            btnStatusAvailable.setBackground(null);
            btnStatusAvailable.setTextColor(getContext().getColor(R.color.text_dim));
            btnStatusOffDuty.setBackground(getContext().getDrawable(R.drawable.bg_segmented_selected_red));
            btnStatusOffDuty.setTextColor(Color.WHITE);
            if (tvDutyStatusLabel != null) {
                tvDutyStatusLabel.setText(isKannada ? "ಕರ್ತವ್ಯ ಸ್ಥಿತಿ: ಕರ್ತವ್ಯದಿಂದ ಹೊರಗೆ" : "Duty Status: OFF DUTY");
                tvDutyStatusLabel.setTextColor(getContext().getColor(R.color.severity_critical));
            }
        }
    }

    private void updateDutyStatus(final String status) {
        if (getContext() == null || getActivity() == null) return;
        SharedPreferences prefs = getActivity().getSharedPreferences("ParkVisionPrefs", Context.MODE_PRIVATE);
        boolean isKannada = "kn".equals(prefs.getString("app_language", "en"));
        final String badgeId = prefs.getString("last_badge_id", "BTP-9482");

        // Sync with Node.js Express backend status
        String prismaStatus = "AVAILABLE".equals(status) ? "Available" : "Off Duty";
        NetworkClient.getInstance().updateStatus(prismaStatus, new NetworkClient.ApiCallback() {
            @Override
            public void onSuccess(String response) {
                Log.d("HomeFragment", "Status updated on backend: " + response);
            }

            @Override
            public void onFailure(String error) {
                Log.e("HomeFragment", "Failed to update status on backend: " + error);
            }
        });

        // Sync status to Firestore
        try {
            FirebaseFirestore.getInstance().collection("officers").document(badgeId.toUpperCase())
                    .update("onDuty", "AVAILABLE".equals(status))
                    .addOnCompleteListener(new OnCompleteListener<Void>() {
                        @Override
                        public void onComplete(@NonNull Task<Void> task) {
                            if (task.isSuccessful()) {
                                Log.d("HomeFragment", "Firestore duty status synced.");
                            }
                        }
                    });
        } catch (Exception e) {
            Log.e("HomeFragment", "Firestore update failed", e);
        }

        // Update UI
        updateDutyStatusUI(status);

        // Update State
        if ("AVAILABLE".equals(status)) {
            mainActivity.setOnDuty(true);
            if (mainActivity.getActiveAssignment() != null) {
                cardAIAlert.setVisibility(View.VISIBLE);
            }
        } else {
            mainActivity.setOnDuty(false);
            cardAIAlert.setVisibility(View.GONE);
        }

        // Status update completed silently
    }


    private void loadDatabaseData() {
        if (getContext() == null || mainActivity == null) return;

        final SharedPreferences prefs = getContext().getSharedPreferences("ParkVisionPrefs", Context.MODE_PRIVATE);
        final String badgeId = prefs.getString("last_badge_id", "BTP-9482");
        final boolean isKannada = "kn".equals(prefs.getString("app_language", "en"));

        // Set placeholders and display loading Toast for cold-start hosted servers
        tvStatsResolved.setText("...");
        tvCompletedCount.setText("...");
        tvStatsReliability.setText("...");
        tvStatsResponse.setText("...");
        mainActivity.showServerLoading("Connecting to Dispatch Server...", "Waking up secure remote database (Render Cloud Service).\nCold starts may require up to 50 seconds. Please stand by.");

        // Fetch officer details and stats dynamically from the REST API
        NetworkClient.getInstance().getOfficers(new NetworkClient.ApiCallback() {
            @Override
            public void onSuccess(final String response) {
                if (getActivity() == null || getView() == null) return;
                getActivity().runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        try {
                            JSONArray arr = new JSONArray(response);
                            boolean found = false;
                            for (int i = 0; i < arr.length(); i++) {
                                JSONObject obj = arr.getJSONObject(i);
                                String dbFirebaseUid = obj.optString("firebase_uid", "");
                                if (badgeId.equalsIgnoreCase(dbFirebaseUid)) {
                                    found = true;
                                    String name = obj.optString("name", "Arjun");
                                    String status = obj.optString("status", "Available");
                                    double performanceScore = obj.optDouble("performance_score", 9.4);
                                    int dbId = obj.optInt("id", 1);
                                    String role = obj.optString("role", "Patrol");

                                    // Save to preferences
                                    SharedPreferences.Editor editor = prefs.edit();
                                    editor.putInt("current_officer_id", dbId);
                                    editor.putFloat("current_performance_score", (float) performanceScore);
                                    editor.putString("current_officer_name", name);
                                    editor.putString("current_officer_role", role);
                                    editor.apply();

                                    // Update greeting name
                                    TextView tvOfficerName = getView().findViewById(R.id.tvOfficerName);
                                    if (tvOfficerName != null) {
                                        tvOfficerName.setText(isKannada ? "ಅಧಿಕಾರಿ " + TranslationUtils.translate(name, true) : "Officer " + name);
                                    }

                                    // Update officer subtext dynamically
                                    TextView tvOfficerSubtext = getView().findViewById(R.id.tvOfficerSubtext);
                                    if (tvOfficerSubtext != null) {
                                        String displayRole = isKannada ? TranslationUtils.translate(role, true) : role;
                                        tvOfficerSubtext.setText((isKannada ? "ಐಡಿ: " : "ID: ") + badgeId + " • " + displayRole);
                                    }

                                    // Update Duty Switch state
                                    boolean isOnDuty = "Available".equalsIgnoreCase(status) || "AVAILABLE".equalsIgnoreCase(status) || "Busy".equalsIgnoreCase(status) || "BUSY".equalsIgnoreCase(status);
                                    mainActivity.setOnDuty(isOnDuty);
                                    updateDutyStatusUI(status);

                                    // Bind Stats
                                    double relVal = performanceScore;
                                    if (relVal > 10.0) {
                                        relVal = relVal / 10.0;
                                    }
                                    tvStatsReliability.setText(String.format("%.0f%%", relVal * 10));

                                    double responseTime = 12.0 - relVal;
                                    if (responseTime < 1.0) responseTime = 1.0;
                                    tvStatsResponse.setText(String.format("%.1f", responseTime) + "m");

                                    int resolvedCount = (int) (relVal * 1.5);
                                    tvStatsResolved.setText(String.valueOf(resolvedCount));
                                    tvCompletedCount.setText(String.valueOf(resolvedCount / 2 + 1));

                                    // Fetch assignments
                                    fetchCurrentAssignments(dbId);
                                    break;
                                }
                             }
                             if (!found) {
                                 Toast.makeText(getContext(), "Officer UID not found in database", Toast.LENGTH_SHORT).show();
                                 mainActivity.hideServerLoading();
                                 tvStatsResolved.setText("--");
                                 tvCompletedCount.setText("--");
                                 tvStatsReliability.setText("--");
                                 tvStatsResponse.setText("--");
                                 mainActivity.setActiveAssignment(null);
                                 cardAIAlert.setVisibility(View.GONE);
                             }
                         } catch (Exception e) {
                             Log.e("HomeFragment", "Error parsing officers: " + e.getMessage());
                             mainActivity.hideServerLoading();
                             tvStatsResolved.setText("--");
                             tvCompletedCount.setText("--");
                             tvStatsReliability.setText("--");
                             tvStatsResponse.setText("--");
                             mainActivity.setActiveAssignment(null);
                             cardAIAlert.setVisibility(View.GONE);
                         }
                     }
                 });
             }

             @Override
             public void onFailure(final String error) {
                 if (getActivity() == null) return;
                 getActivity().runOnUiThread(new Runnable() {
                     @Override
                     public void run() {
                         Log.e("HomeFragment", "Failed to fetch officer stats: " + error);
                         Toast.makeText(getContext(), "Failed to load dashboard stats: " + error, Toast.LENGTH_LONG).show();
                         mainActivity.hideServerLoading();
                         // Reset stats views on network error to prevent showing outdated SQLite data
                         tvStatsResolved.setText("--");
                         tvCompletedCount.setText("--");
                         tvStatsReliability.setText("--");
                         tvStatsResponse.setText("--");
                         mainActivity.setActiveAssignment(null);
                         cardAIAlert.setVisibility(View.GONE);
                     }
                 });
             }
         });
     }

    private void fetchCurrentAssignments(int officerDbId) {
        if (getContext() == null || mainActivity == null) return;

        SharedPreferences prefs = getContext().getSharedPreferences("ParkVisionPrefs", Context.MODE_PRIVATE);
        final boolean isKannada = "kn".equals(prefs.getString("app_language", "en"));

        NetworkClient.getInstance().getCurrentAssignments(officerDbId, new NetworkClient.ApiCallback() {
            @Override
            public void onSuccess(String response) {
                if (mainActivity != null) {
                    mainActivity.hideServerLoading();
                }
                try {
                    JSONArray arr = new JSONArray(response);
                    if (arr.length() > 0) {
                        JSONObject assignmentObj = arr.getJSONObject(arr.length() - 1); // Get latest assignment
                        int assignmentId = assignmentObj.getInt("id");

                        // Save assignment_id
                        SharedPreferences.Editor editor = getContext().getSharedPreferences("ParkVisionPrefs", Context.MODE_PRIVATE).edit();
                        editor.putInt("current_assignment_id", assignmentId);
                        editor.apply();

                        JSONObject hotspotObj = assignmentObj.getJSONObject("hotspot");
                        String name = hotspotObj.has("location") ? hotspotObj.getString("location") : (hotspotObj.has("name") ? hotspotObj.getString("name") : "Unknown Location");
                        double x = hotspotObj.has("lat") ? hotspotObj.getDouble("lat") : (hotspotObj.has("x") ? hotspotObj.getDouble("x") : 12.9716);
                        double y = hotspotObj.has("lng") ? hotspotObj.getDouble("lng") : (hotspotObj.has("y") ? hotspotObj.getDouble("y") : 77.5946);
                        String severity = hotspotObj.has("risk_level") ? hotspotObj.getString("risk_level") : (hotspotObj.has("severity") ? hotspotObj.getString("severity") : "Medium");
                        
                        double impact = hotspotObj.has("severity_score") ? hotspotObj.getDouble("severity_score") : (hotspotObj.has("impact_score") ? hotspotObj.getDouble("impact_score") : 5.0);
                        
                        int color = hotspotObj.has("color") ? hotspotObj.getInt("color") : 0xFF06D6A0;
                        if (!hotspotObj.has("color")) {
                            if ("Critical".equalsIgnoreCase(severity) || "CRITICAL".equalsIgnoreCase(severity)) {
                                color = 0xFFFF4D6D;
                            } else if ("High".equalsIgnoreCase(severity) || "HIGH".equalsIgnoreCase(severity)) {
                                color = 0xFFFF9F1C;
                            } else if ("Medium".equalsIgnoreCase(severity) || "MEDIUM".equalsIgnoreCase(severity)) {
                                color = 0xFFFFD166;
                            } else if ("Low".equalsIgnoreCase(severity) || "LOW".equalsIgnoreCase(severity)) {
                                color = 0xFF06D6A0;
                            }
                        }
                        
                        String violation = hotspotObj.has("violation_type") ? hotspotObj.getString("violation_type") : "Illegal Parking";
                        String vehicle = hotspotObj.has("vehicle_type") ? hotspotObj.getString("vehicle_type") : "Four Wheeler";

                        InteractiveMapView.Hotspot h = new InteractiveMapView.Hotspot(name, (float)x, (float)y, severity, color, violation, vehicle, impact);
                        mainActivity.setActiveAssignment(h);

                        // Update AI Alert UI
                        TextView tvAlertLocationName = getView() != null ? getView().findViewById(R.id.tvAlertLocationName) : null;
                        TextView tvAlertSeverity = getView() != null ? getView().findViewById(R.id.tvAlertSeverity) : null;
                        if (tvAlertLocationName != null) {
                            tvAlertLocationName.setText(TranslationUtils.translate(name, isKannada));
                        }
                        if (tvAlertSeverity != null) {
                            tvAlertSeverity.setText(String.valueOf((int) (impact * 100)));
                        }

                        if (mainActivity.isOnDuty()) {
                            cardAIAlert.setVisibility(View.VISIBLE);
                        } else {
                            cardAIAlert.setVisibility(View.GONE);
                        }
                    } else {
                        mainActivity.setActiveAssignment(null);
                        cardAIAlert.setVisibility(View.GONE);
                    }
                } catch (Exception e) {
                    Log.e("HomeFragment", "JSON parse error: ", e);
                }
            }

            @Override
            public void onFailure(String error) {
                if (mainActivity != null) {
                    mainActivity.hideServerLoading();
                }
                Log.e("HomeFragment", "Failed to fetch assignments: " + error);
                mainActivity.setActiveAssignment(null);
                cardAIAlert.setVisibility(View.GONE);
                Toast.makeText(getContext(), "Failed to load active assignments from server.", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
