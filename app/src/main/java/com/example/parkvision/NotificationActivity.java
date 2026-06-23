package com.example.parkvision;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.List;

public class NotificationActivity extends AppCompatActivity {

    private LinearLayout layoutNotifList;
    private TextView tabNotifAssignments;
    private TextView tabNotifAchievements;
    private TextView tabNotifSystem;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notification);

        layoutNotifList = findViewById(R.id.layoutNotifList);
        tabNotifAssignments = findViewById(R.id.tabNotifAssignments);
        tabNotifAchievements = findViewById(R.id.tabNotifAchievements);
        tabNotifSystem = findViewById(R.id.tabNotifSystem);
        dbHelper = new DatabaseHelper(this);

        // Back action
        findViewById(R.id.btnNotifBack).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        // Update layout translations based on preferences
        updateLanguageUI();

        // Tab selection listeners
        tabNotifAssignments.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                selectTab(tabNotifAssignments);
                loadAssignmentsNotifications();
            }
        });

        tabNotifAchievements.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                selectTab(tabNotifAchievements);
                loadAchievementsNotifications();
            }
        });

        tabNotifSystem.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                selectTab(tabNotifSystem);
                loadSystemNotifications();
            }
        });

        // Load default tab
        loadAssignmentsNotifications();
    }

    private void updateLanguageUI() {
        android.content.SharedPreferences prefs = getSharedPreferences("ParkVisionPrefs", Context.MODE_PRIVATE);
        boolean isKannada = "kn".equals(prefs.getString("app_language", "en"));

        TextView tvNotifTitle = findViewById(R.id.tvNotifTitle);
        if (isKannada) {
            if (tvNotifTitle != null) tvNotifTitle.setText("ಅಧಿಸೂಚನೆಗಳು");
            tabNotifAssignments.setText("ನಿಯೋಜನೆಗಳು");
            tabNotifAchievements.setText("ಸಾಧನೆಗಳು");
            tabNotifSystem.setText("ಸಿಸ್ಟಮ್ ಎಚ್ಚರಿಕೆಗಳು");
        } else {
            if (tvNotifTitle != null) tvNotifTitle.setText("Notifications");
            tabNotifAssignments.setText("Assignments");
            tabNotifAchievements.setText("Achievements");
            tabNotifSystem.setText("System Alerts");
        }
    }

    private void selectTab(TextView selectedTab) {
        // Dim all
        tabNotifAssignments.setTextColor(getColor(R.color.text_secondary));
        tabNotifAssignments.setTypeface(null, android.graphics.Typeface.NORMAL);
        tabNotifAchievements.setTextColor(getColor(R.color.text_secondary));
        tabNotifAchievements.setTypeface(null, android.graphics.Typeface.NORMAL);
        tabNotifSystem.setTextColor(getColor(R.color.text_secondary));
        tabNotifSystem.setTypeface(null, android.graphics.Typeface.NORMAL);

        // Highlight selected
        selectedTab.setTextColor(getColor(R.color.accent_cyan));
        selectedTab.setTypeface(null, android.graphics.Typeface.BOLD);
    }

    private void loadAssignmentsNotifications() {
        layoutNotifList.removeAllViews();
        android.content.SharedPreferences prefs = getSharedPreferences("ParkVisionPrefs", Context.MODE_PRIVATE);
        int officerId = prefs.getInt("current_officer_id", -1);

        if (officerId == -1) {
            addNotificationItem("No Session", "No active officer session found. Please log in first.", "Just now", R.color.text_secondary);
            return;
        }

        NetworkClient.getInstance().getCurrentAssignments(officerId, new NetworkClient.ApiCallback() {
            @Override
            public void onSuccess(final String response) {
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        try {
                            JSONArray arr = new JSONArray(response);
                            boolean found = false;
                            for (int i = 0; i < arr.length(); i++) {
                                JSONObject assignmentObj = arr.getJSONObject(i);
                                String status = assignmentObj.optString("status", "pending");
                                JSONObject hotspotObj = assignmentObj.getJSONObject("hotspot");
                                String loc = hotspotObj.has("location") ? hotspotObj.getString("location") : (hotspotObj.has("name") ? hotspotObj.getString("name") : "Unknown Location");
                                String risk = hotspotObj.has("risk_level") ? hotspotObj.getString("risk_level") : (hotspotObj.has("severity") ? hotspotObj.getString("severity") : "Medium");

                                int color = R.color.accent_cyan;
                                if ("Critical".equalsIgnoreCase(risk) || "CRITICAL".equalsIgnoreCase(risk)) {
                                    color = R.color.severity_critical;
                                } else if ("High".equalsIgnoreCase(risk) || "HIGH".equalsIgnoreCase(risk)) {
                                    color = R.color.severity_high;
                                }

                                String title = "pending".equalsIgnoreCase(status) ? "New Pending Mission" : "Active Mission Guidance";
                                String desc = "Location: " + loc + " | Risk Level: " + risk;
                                String time = "Just now";

                                addNotificationItem(title, desc, time, color);
                                found = true;
                            }
                            if (!found) {
                                addNotificationItem("No Assignments Logs", "You have no active pending or accepted missions currently.", "Just now", R.color.text_secondary);
                            }
                        } catch (Exception e) {
                            android.util.Log.e("NotificationActivity", "Error parsing current assignments: " + e.getMessage());
                            addNotificationItem("No Assignments Logs", "Failed to parse assignments.", "Just now", R.color.text_secondary);
                        }
                    }
                });
            }

            @Override
            public void onFailure(final String error) {
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        android.util.Log.e("NotificationActivity", "Failed to fetch assignments logs: " + error);
                        Toast.makeText(NotificationActivity.this, "Failed to load notifications: " + error, Toast.LENGTH_LONG).show();
                        addNotificationItem("Connection Error", "Could not retrieve assignments from Render server.", "Just now", R.color.severity_critical);
                    }
                });
            }
        });
    }

    private void loadAchievementsNotifications() {
        layoutNotifList.removeAllViews();
        android.content.SharedPreferences prefs = getSharedPreferences("ParkVisionPrefs", Context.MODE_PRIVATE);
        float performanceScore = prefs.getFloat("current_performance_score", 94.0f);
        if (performanceScore <= 10.0f) {
            performanceScore = performanceScore * 10.0f;
        }
        
        int resolved = (int) (performanceScore / 7.0f);
        boolean found = false;
        
        if (resolved > 0) {
            addNotificationItem("Badge Earned!", "Rapid Responder badge unlocked. Cleared your first parking violation!", "Just now", R.color.accent_cyan);
            found = true;
        }
        if (resolved >= 5) {
            addNotificationItem("Badge Earned!", "Reliable Officer badge unlocked. 5+ successful dispatches processed.", "Today", R.color.green_accent);
            found = true;
        }
        if (resolved >= 10) {
            addNotificationItem("Badge Earned!", "Duty Champion badge unlocked. 10+ smart enforcement missions cleared.", "Today", R.color.severity_critical);
            found = true;
        }
        if (!found) {
            addNotificationItem("No Badges Unlocked", "Complete violations dispatches to unlock achievement badges.", "Today", R.color.text_secondary);
        }
    }

    private void loadSystemNotifications() {
        layoutNotifList.removeAllViews();
        addNotificationItem("System Connected", "GPS localized telemetry is online. BTP dispatcher servers synced.", "Just now", R.color.accent_blue);
        addNotificationItem("Secure Link Active", "Connected to Render server https://police-dispatch-server.onrender.com", "1 min ago", R.color.accent_blue);
        addNotificationItem("AI Predictor Online", "Hotspots real-time risk severity models running successfully.", "Today", R.color.accent_cyan);
    }

    private void addNotificationItem(String title, String desc, String time, int highlightColorId) {
        android.content.SharedPreferences prefs = getSharedPreferences("ParkVisionPrefs", Context.MODE_PRIVATE);
        boolean isKannada = "kn".equals(prefs.getString("app_language", "en"));

        String translatedTitle = TranslationUtils.translate(title, isKannada);
        String translatedDesc = TranslationUtils.translate(desc, isKannada);
        String translatedTime = TranslationUtils.translate(time, isKannada);

        CardView card = new CardView(this);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, 0, 0, 12);
        card.setLayoutParams(lp);
        card.setRadius(10f);
        card.setCardBackgroundColor(getColor(R.color.bg_card));

        LinearLayout inner = new LinearLayout(this);
        inner.setOrientation(LinearLayout.VERTICAL);
        inner.setPadding(16, 16, 16, 16);

        // Header (Title & Time)
        RelativeLayout rlHeader = new RelativeLayout(this);
        TextView tvTitle = new TextView(this);
        tvTitle.setText(translatedTitle);
        tvTitle.setTextColor(getColor(highlightColorId));
        tvTitle.setTextSize(13f);
        tvTitle.setTypeface(null, android.graphics.Typeface.BOLD);

        TextView tvTime = new TextView(this);
        tvTime.setText(translatedTime);
        tvTime.setTextColor(getColor(R.color.text_dim));
        tvTime.setTextSize(10f);

        RelativeLayout.LayoutParams titleLp = new RelativeLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        titleLp.addRule(RelativeLayout.ALIGN_PARENT_LEFT);
        tvTitle.setLayoutParams(titleLp);

        RelativeLayout.LayoutParams timeLp = new RelativeLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        timeLp.addRule(RelativeLayout.ALIGN_PARENT_RIGHT);
        tvTime.setLayoutParams(timeLp);

        rlHeader.addView(tvTitle);
        rlHeader.addView(tvTime);

        // Body (Desc)
        TextView tvDesc = new TextView(this);
        tvDesc.setText(translatedDesc);
        tvDesc.setTextColor(getColor(R.color.white));
        tvDesc.setTextSize(12f);
        tvDesc.setPadding(0, 6, 0, 0);
        tvDesc.setLineSpacing(4, 1);

        inner.addView(rlHeader);
        inner.addView(tvDesc);
        card.addView(inner);

        card.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(NotificationActivity.this, translatedTitle + ": " + translatedTime, Toast.LENGTH_SHORT).show();
            }
        });

        layoutNotifList.addView(card);
    }
}
