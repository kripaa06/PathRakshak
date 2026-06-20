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

public class NotificationActivity extends AppCompatActivity {

    private LinearLayout layoutNotifList;
    private TextView tabNotifAssignments;
    private TextView tabNotifAchievements;
    private TextView tabNotifSystem;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notification);

        layoutNotifList = findViewById(R.id.layoutNotifList);
        tabNotifAssignments = findViewById(R.id.tabNotifAssignments);
        tabNotifAchievements = findViewById(R.id.tabNotifAchievements);
        tabNotifSystem = findViewById(R.id.tabNotifSystem);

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
        addNotificationItem("New Mission Assigned", "KR Market Junction. Severity: 920. Priority deployment recommended.", "2 min ago", R.color.severity_critical);
        addNotificationItem("Mission Completed", "Brigade Road Crossing cleared. Response: 2.4 min.", "1 hour ago", R.color.green_accent);
        addNotificationItem("Incident Cleared", "MG Road double parking cleared and ticketed.", "3 hours ago", R.color.green_accent);
    }

    private void loadAchievementsNotifications() {
        layoutNotifList.removeAllViews();
        addNotificationItem("Badge Earned!", "Rapid Responder badge unlocked for completing 50 missions.", "4 hours ago", R.color.accent_blue);
        addNotificationItem("Badge Earned!", "Reliable Officer badge unlocked. 96% completion rate achieved.", "1 day ago", R.color.green_accent);
    }

    private void loadSystemNotifications() {
        layoutNotifList.removeAllViews();
        addNotificationItem("Promotion Recommendation Logs", "Officer Arjun is recommended for ASI selection review committee.", "2 hours ago", R.color.accent_cyan);
        addNotificationItem("Database Sync Completed", "Shift logs synced with BTP Central Server.", "5 hours ago", R.color.text_secondary);
        addNotificationItem("Shift Started", "GPS connectivity logged and verified.", "8 hours ago", R.color.accent_blue);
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
