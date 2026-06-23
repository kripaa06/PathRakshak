package com.example.parkvision;

import android.content.Context;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import org.json.JSONArray;
import org.json.JSONObject;
import android.util.Log;

public class PerformanceFragment extends Fragment {

    private RadarChartView radarChartView;
    private TextView tabOverview;
    private TextView tabWeekly;
    private TextView tabMonthly;

    private final float[] OVERVIEW_BASE = {0.85f, 0.96f, 0.92f, 0.94f, 0.88f};
    private final float[] WEEKLY_BASE = {0.75f, 0.88f, 0.90f, 0.82f, 0.85f};
    private final float[] MONTHLY_BASE = {0.92f, 0.98f, 0.95f, 0.96f, 0.94f};

    private int currentTabMode = 0; // 0 = Overview, 1 = Weekly, 2 = Monthly
    private String currentOfficerName = "Arjun";
    private double currentOfficerScore = 92.0;
    private int currentOfficerRank = 5;
    private boolean isDataLoaded = false;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_performance, container, false);

        radarChartView = view.findViewById(R.id.radarChartView);
        tabOverview = view.findViewById(R.id.tabOverview);
        tabWeekly = view.findViewById(R.id.tabWeekly);
        tabMonthly = view.findViewById(R.id.tabMonthly);

        // Tab selection logic
        tabOverview.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                currentTabMode = 0;
                bindDynamicData();
            }
        });

        tabWeekly.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                currentTabMode = 1;
                bindDynamicData();
                if (getActivity() != null) {
                    android.content.SharedPreferences prefs = getActivity().getSharedPreferences("ParkVisionPrefs", Context.MODE_PRIVATE);
                    boolean isKannada = "kn".equals(prefs.getString("app_language", "en"));
                    Toast.makeText(getActivity(), isKannada ? "ವಾರದ ವಿಶ್ಲೇಷಣೆಯನ್ನು ಲೋಡ್ ಮಾಡಲಾಗಿದೆ" : "Loaded Weekly Analytics", Toast.LENGTH_SHORT).show();
                }
            }
        });

        tabMonthly.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                currentTabMode = 2;
                bindDynamicData();
                if (getActivity() != null) {
                    android.content.SharedPreferences prefs = getActivity().getSharedPreferences("ParkVisionPrefs", Context.MODE_PRIVATE);
                    boolean isKannada = "kn".equals(prefs.getString("app_language", "en"));
                    Toast.makeText(getActivity(), isKannada ? "ತಿಂಗಳ ವಿಶ್ಲೇಷಣೆಯನ್ನು ಲೋಡ್ ಮಾಡಲಾಗಿದೆ" : "Loaded Monthly Analytics", Toast.LENGTH_SHORT).show();
                }
            }
        });

        updateLanguageUI(view);
        loadPerformanceData(view);

        return view;
    }

    private void highlightTab(TextView tab) {
        if (getContext() == null) return;
        tab.setTextColor(getContext().getColor(R.color.accent_cyan));
        tab.setTypeface(null, android.graphics.Typeface.BOLD);
    }

    private void dimTab(TextView tab) {
        if (getContext() == null) return;
        tab.setTextColor(getContext().getColor(R.color.text_secondary));
        tab.setTypeface(null, android.graphics.Typeface.NORMAL);
    }

    private void updateLanguageUI(View view) {
        if (getActivity() == null) return;
        android.content.SharedPreferences prefs = getActivity().getSharedPreferences("ParkVisionPrefs", Context.MODE_PRIVATE);
        boolean isKannada = "kn".equals(prefs.getString("app_language", "en"));

        TextView tvPerformanceTitle = view.findViewById(R.id.tvPerformanceTitle);
        TextView tvPerformanceScoreLabel = view.findViewById(R.id.tvPerformanceScoreLabel);
        TextView tvPerformanceRankLabel = view.findViewById(R.id.tvPerformanceRankLabel);
        TextView tvBadgesTitle = view.findViewById(R.id.tvBadgesTitle);
        TextView tvBadgeRapidLabel = view.findViewById(R.id.tvBadgeRapidLabel);
        TextView tvBadgeReliableLabel = view.findViewById(R.id.tvBadgeReliableLabel);
        TextView tvBadgeDutyLabel = view.findViewById(R.id.tvBadgeDutyLabel);
        TextView tvBadgeProgressLabel = view.findViewById(R.id.tvBadgeProgressLabel);
        TextView tvBadgeProgressMissions = view.findViewById(R.id.tvBadgeProgressMissions);

        TextView tvLeaderboardTitle = view.findViewById(R.id.tvLeaderboardTitle);
        TextView tvLeaderboardRankDetailsLabel = view.findViewById(R.id.tvLeaderboardRankDetailsLabel);
        TextView tvLeaderboardCurrentRank = view.findViewById(R.id.tvLeaderboardCurrentRank);
        TextView tvLeaderboardRow1 = view.findViewById(R.id.tvLeaderboardRow1);
        TextView tvLeaderboardRow2 = view.findViewById(R.id.tvLeaderboardRow2);
        TextView tvLeaderboardRow3 = view.findViewById(R.id.tvLeaderboardRow3);
        TextView tvLeaderboardRowYou = view.findViewById(R.id.tvLeaderboardRowYou);

        TextView tvAwardsTitle = view.findViewById(R.id.tvAwardsTitle);
        TextView tvAwardsDesc = view.findViewById(R.id.tvAwardsDesc);

        TextView tvCopilotTitle = view.findViewById(R.id.tvCopilotTitle);
        TextView tvPromotionStatusLabel = view.findViewById(R.id.tvPromotionStatusLabel);
        TextView tvPromotionStatus = view.findViewById(R.id.tvPromotionStatus);
        TextView tvEvaluationFactorsTitle = view.findViewById(R.id.tvEvaluationFactorsTitle);
        TextView tvFactor1Label = view.findViewById(R.id.tvFactor1Label);
        TextView tvFactor2Label = view.findViewById(R.id.tvFactor2Label);
        TextView tvFactor3Label = view.findViewById(R.id.tvFactor3Label);

        TextView tvRemarkTitle = view.findViewById(R.id.tvRemarkTitle);
        TextView tvRemarkDesc = view.findViewById(R.id.tvRemarkDesc);

        if (isKannada) {
            if (tvPerformanceTitle != null) tvPerformanceTitle.setText("ಕಾರ್ಯಕ್ಷಮತೆ");
            tabOverview.setText("ಅವಲೋಕನ");
            tabWeekly.setText("ವಾರದ");
            tabMonthly.setText("ತಿಂಗಳ");

            if (tvPerformanceScoreLabel != null) tvPerformanceScoreLabel.setText("ಕಾರ್ಯಕ್ಷಮತೆಯ ಸ್ಕೋರ್ --");
            if (tvPerformanceRankLabel != null) tvPerformanceRankLabel.setText("ಶ್ರೇಣಿ --");
            if (tvBadgesTitle != null) tvBadgesTitle.setText("ಅನ್‌ಲಾಕ್ ಮಾಡಲಾದ ಬ್ಯಾಡ್ಜ್‌ಗಳು");
            if (tvBadgeRapidLabel != null) tvBadgeRapidLabel.setText("ರಾಪಿಡ್ ರೆಸ್ಪಾಂಡರ್\n(ಲಾಕ್ ಆಗಿದೆ)");
            if (tvBadgeReliableLabel != null) tvBadgeReliableLabel.setText("ವಿಶ್ವಾಸಾರ್ಹ ಅಧಿಕಾರಿ\n(ಲಾಕ್ ಆಗಿದೆ)");
            if (tvBadgeDutyLabel != null) tvBadgeDutyLabel.setText("ಡ್ಯೂಟಿ ಚಾಂಪಿಯನ್\n(ಲಾಕ್ ಆಗಿದೆ)");
            if (tvBadgeProgressLabel != null) tvBadgeProgressLabel.setText("ಎಲೈಟ್ ಆಫೀಸರ್ ಬ್ಯಾಡ್ಜ್ ಪ್ರಗತಿ");
            if (tvBadgeProgressMissions != null) tvBadgeProgressMissions.setText("0 / 100 ಮಿಷನ್‌ಗಳು");

            if (tvLeaderboardTitle != null) tvLeaderboardTitle.setText("ಬಹುಮಾನಗಳ ಲೀಡರ್‌ಬೋರ್ಡ್");
            if (tvLeaderboardRankDetailsLabel != null) tvLeaderboardRankDetailsLabel.setText("ಶ್ರೇಣಿ ವಿವರಗಳು");
            if (tvLeaderboardCurrentRank != null) tvLeaderboardCurrentRank.setText("ಪ್ರಸ್ತುತ ಶ್ರೇಣಿ: --");
            if (tvLeaderboardRow1 != null) tvLeaderboardRow1.setText("1. --");
            if (tvLeaderboardRow2 != null) tvLeaderboardRow2.setText("2. --");
            if (tvLeaderboardRow3 != null) tvLeaderboardRow3.setText("3. --");
            if (tvLeaderboardRowYou != null) tvLeaderboardRowYou.setText("ಲೋಡ್ ಮಾಡಲಾಗುತ್ತಿದೆ...");

            if (tvAwardsTitle != null) tvAwardsTitle.setText("ಗಳಿಸಿದ ಪ್ರಶಸ್ತಿಗಳು");
            if (tvAwardsDesc != null) tvAwardsDesc.setText("⚡ ಅತ್ಯುತ್ತಮ ಪ್ರತಿಕ್ರಿಯೆಗಾರ (ವೇಗದ ರವಾನೆ ಪ್ರತಿಕ್ರಿಯೆಗಳು)\n⏱ ವೇಗವಾಗಿ ಆಗಮನ (ತಕ್ಷಣದ ಇಟಿಎ ಕ್ಲಿಯರೆನ್ಸ್)\n🌟 ಉನ್ನತ ಪ್ರದರ್ಶನಕಾರ (ಗಂಭೀರ ಹಾಟ್‌ಸ್ಪಾಟ್‌ಗಳನ್ನು ತೆರವುಗೊಳಿಸಲಾಗಿದೆ)");

            if (tvCopilotTitle != null) tvCopilotTitle.setText("AI ಕೋಪೈಲಟ್ ಶಿಫಾರಸು");
            if (tvPromotionStatusLabel != null) tvPromotionStatusLabel.setText("ಬಡ್ತಿ ಸ್ಥಿತಿ");
            if (tvPromotionStatus != null) tvPromotionStatus.setText("ಲೋಡ್ ಆಗುತ್ತಿದೆ...");
            if (tvEvaluationFactorsTitle != null) tvEvaluationFactorsTitle.setText("ಮೌಲ್ಯಮಾಪನ ಅಂಶಗಳು");
            if (tvFactor1Label != null) tvFactor1Label.setText("✓ ಕಾರ್ಯಕ್ಷಮತೆಯ ಸ್ಕೋರ್");
            if (tvFactor2Label != null) tvFactor2Label.setText("✓ ವಿಶ್ವಾಸಾರ್ಹತೆಯ ಸ್ಕೋರ್");
            if (tvFactor3Label != null) tvFactor3Label.setText("✓ ಪೂರ್ಣಗೊಳಿಸುವಿಕೆ ದರ");

            if (tvRemarkTitle != null) tvRemarkTitle.setText("AI ಹೇಳಿಕೆ");
            if (tvRemarkDesc != null) tvRemarkDesc.setText("\"ಲೋಡ್ ಮಾಡಲಾಗುತ್ತಿದೆ...\"");
        } else {
            if (tvPerformanceTitle != null) tvPerformanceTitle.setText("Performance");
            tabOverview.setText("Overview");
            tabWeekly.setText("Weekly");
            tabMonthly.setText("Monthly");

            if (tvPerformanceScoreLabel != null) tvPerformanceScoreLabel.setText("Performance Score --");
            if (tvPerformanceRankLabel != null) tvPerformanceRankLabel.setText("Rank --");
            if (tvBadgesTitle != null) tvBadgesTitle.setText("Badges Unlocked");
            if (tvBadgeRapidLabel != null) tvBadgeRapidLabel.setText("Rapid Responder\n(LOCKED)");
            if (tvBadgeReliableLabel != null) tvBadgeReliableLabel.setText("Reliable Officer\n(LOCKED)");
            if (tvBadgeDutyLabel != null) tvBadgeDutyLabel.setText("Duty Champion\n(LOCKED)");
            if (tvBadgeProgressLabel != null) tvBadgeProgressLabel.setText("Elite Officer Badge Progress");
            if (tvBadgeProgressMissions != null) tvBadgeProgressMissions.setText("0 / 100 Missions");

            if (tvLeaderboardTitle != null) tvLeaderboardTitle.setText("Rewards Leaderboard");
            if (tvLeaderboardRankDetailsLabel != null) tvLeaderboardRankDetailsLabel.setText("Rank Details");
            if (tvLeaderboardCurrentRank != null) tvLeaderboardCurrentRank.setText("Current Rank: --");
            if (tvLeaderboardRow1 != null) tvLeaderboardRow1.setText("1. --");
            if (tvLeaderboardRow2 != null) tvLeaderboardRow2.setText("2. --");
            if (tvLeaderboardRow3 != null) tvLeaderboardRow3.setText("3. --");
            if (tvLeaderboardRowYou != null) tvLeaderboardRowYou.setText("Loading...");

            if (tvAwardsTitle != null) tvAwardsTitle.setText("Awards Earned");
            if (tvAwardsDesc != null) tvAwardsDesc.setText("⚡ Best Responder (Fast dispatch responses)\n⏱ Fastest Arrival (Immediate ETA clearances)\n🌟 Top Performer (Critical hotspots cleared)");

            if (tvCopilotTitle != null) tvCopilotTitle.setText("AI Copilot Recommendation");
            if (tvPromotionStatusLabel != null) tvPromotionStatusLabel.setText("Promotion Status");
            if (tvPromotionStatus != null) tvPromotionStatus.setText("Loading...");
            if (tvEvaluationFactorsTitle != null) tvEvaluationFactorsTitle.setText("Evaluation Factors");
            if (tvFactor1Label != null) tvFactor1Label.setText("✓ Performance Score");
            if (tvFactor2Label != null) tvFactor2Label.setText("✓ Reliability Score");
            if (tvFactor3Label != null) tvFactor3Label.setText("✓ Completion Rate");

            if (tvRemarkTitle != null) tvRemarkTitle.setText("AI Remark");
            if (tvRemarkDesc != null) tvRemarkDesc.setText("\"Loading...\"");
        }

        bindDynamicData(view);
    }

    private void bindDynamicData() {
        bindDynamicData(getView());
    }

    private void bindDynamicData(View view) {
        if (view == null) return;

        updateTabsUI(view, currentTabMode);

        if (!isDataLoaded) return;
        if (getActivity() == null || getContext() == null) return;

        android.content.SharedPreferences prefs = getActivity().getSharedPreferences("ParkVisionPrefs", Context.MODE_PRIVATE);
        boolean isKannada = "kn".equals(prefs.getString("app_language", "en"));

        // Calculate score and rank based on mode
        double score = currentOfficerScore;
        int rank = currentOfficerRank;

        if (currentTabMode == 1) { // Weekly
            score = Math.max(50.0, currentOfficerScore - 4.0);
            rank = Math.min(250, currentOfficerRank + 2);
        } else if (currentTabMode == 2) { // Monthly
            score = Math.min(100.0, currentOfficerScore + 2.0);
            rank = Math.max(1, currentOfficerRank - 1);
        }

        // Update score label
        TextView tvPerformanceScoreLabel = view.findViewById(R.id.tvPerformanceScoreLabel);
        if (tvPerformanceScoreLabel != null) {
            String scoreText = isKannada ? "ಕಾರ್ಯಕ್ಷಮತೆಯ ಸ್ಕೋರ್ " + String.format("%.0f%%", score) : "Performance Score " + String.format("%.0f%%", score);
            tvPerformanceScoreLabel.setText(scoreText);
        }

        // Update Rank Label
        TextView tvPerformanceRankLabel = view.findViewById(R.id.tvPerformanceRankLabel);
        if (tvPerformanceRankLabel != null) {
            String ordinal;
            if (isKannada) {
                ordinal = rank + " ನೇ (ಅತ್ಯುತ್ತಮ)";
            } else {
                if (rank == 1) ordinal = "1st";
                else if (rank == 2) ordinal = "2nd";
                else if (rank == 3) ordinal = "3rd";
                else ordinal = rank + "th";
                ordinal = "Rank " + ordinal + " (Outstanding)";
            }
            tvPerformanceRankLabel.setText(ordinal);
        }

        // Update radar chart values
        float scale = (float) (score / 92.0f);
        float[] base = (currentTabMode == 0) ? OVERVIEW_BASE : (currentTabMode == 1 ? WEEKLY_BASE : MONTHLY_BASE);
        float[] scaledData = new float[5];
        for (int i = 0; i < 5; i++) {
            scaledData[i] = Math.min(1.0f, base[i] * scale);
        }
        if (radarChartView != null) {
            radarChartView.setPerformanceValues(scaledData);
        }

        // Badges binding
        ImageView ivRapid = view.findViewById(R.id.ivBadgeRapid);
        ImageView ivReliable = view.findViewById(R.id.ivBadgeReliable);
        ImageView ivDuty = view.findViewById(R.id.ivBadgeDuty);
        TextView tvRapid = view.findViewById(R.id.tvBadgeRapidLabel);
        TextView tvReliable = view.findViewById(R.id.tvBadgeReliableLabel);
        TextView tvDuty = view.findViewById(R.id.tvBadgeDutyLabel);
        TextView tvProgressMissions = view.findViewById(R.id.tvBadgeProgressMissions);
        ProgressBar pbProgress = view.findViewById(R.id.pbBadgeProgress);

        int missionsCompleted = (int) (currentOfficerScore * 0.85);
        if (pbProgress != null) pbProgress.setProgress(missionsCompleted);
        if (tvProgressMissions != null) {
            tvProgressMissions.setText(missionsCompleted + (isKannada ? " / 100 ಮಿಷನ್‌ಗಳು" : " / 100 Missions"));
        }

        // Rapid Responder >= 75
        boolean rapidUnlocked = currentOfficerScore >= 75;
        if (ivRapid != null) {
            if (rapidUnlocked) ivRapid.clearColorFilter();
            else ivRapid.setColorFilter(Color.parseColor("#808080"), android.graphics.PorterDuff.Mode.MULTIPLY);
        }
        if (tvRapid != null) {
            tvRapid.setText(isKannada ? "ರಾಪಿಡ್ ರೆಸ್ಪಾಂಡರ್\n(" + (rapidUnlocked ? "ಅನ್‌ಲಾಕ್ ಆಗಿದೆ" : "ಲಾಕ್ ಆಗಿದೆ") + ")" : "Rapid Responder\n(" + (rapidUnlocked ? "UNLOCKED" : "LOCKED") + ")");
            tvRapid.setTextColor(ContextCompat.getColor(getContext(), rapidUnlocked ? R.color.accent_cyan : R.color.text_dim));
        }

        // Reliable Officer >= 85
        boolean reliableUnlocked = currentOfficerScore >= 85;
        if (ivReliable != null) {
            if (reliableUnlocked) ivReliable.clearColorFilter();
            else ivReliable.setColorFilter(Color.parseColor("#808080"), android.graphics.PorterDuff.Mode.MULTIPLY);
        }
        if (tvReliable != null) {
            tvReliable.setText(isKannada ? "ವಿಶ್ವಾಸಾರ್ಹ ಅಧಿಕಾರಿ\n(" + (reliableUnlocked ? "ಅನ್‌ಲಾಕ್ ಆಗಿದೆ" : "ಲಾಕ್ ಆಗಿದೆ") + ")" : "Reliable Officer\n(" + (reliableUnlocked ? "UNLOCKED" : "LOCKED") + ")");
            tvReliable.setTextColor(ContextCompat.getColor(getContext(), reliableUnlocked ? R.color.accent_cyan : R.color.text_dim));
        }

        // Duty Champion >= 95
        boolean dutyUnlocked = currentOfficerScore >= 95;
        if (ivDuty != null) {
            if (dutyUnlocked) ivDuty.clearColorFilter();
            else ivDuty.setColorFilter(Color.parseColor("#808080"), android.graphics.PorterDuff.Mode.MULTIPLY);
        }
        if (tvDuty != null) {
            tvDuty.setText(isKannada ? "ಡ್ಯೂಟಿ ಚಾಂಪಿಯನ್\n(" + (dutyUnlocked ? "ಅನ್‌ಲಾಕ್ ಆಗಿದೆ" : "ಲಾಕ್ ಆಗಿದೆ") + ")" : "Duty Champion\n(" + (dutyUnlocked ? "UNLOCKED" : "LOCKED") + ")");
            tvDuty.setTextColor(ContextCompat.getColor(getContext(), dutyUnlocked ? R.color.accent_cyan : R.color.text_dim));
        }

        // 3. AI Copilot Recommendation
        TextView tvPromoScore = view.findViewById(R.id.tvPromotionScore);
        TextView tvPromoStatus = view.findViewById(R.id.tvPromotionStatus);
        TextView tvFact1 = view.findViewById(R.id.tvFactor1Score);
        TextView tvFact2 = view.findViewById(R.id.tvFactor2Score);
        TextView tvFact3 = view.findViewById(R.id.tvFactor3Score);
        TextView tvRemark = view.findViewById(R.id.tvRemarkDesc);

        if (tvPromoScore != null) {
            tvPromoScore.setText(String.format("%.0f%%", currentOfficerScore));
        }

        boolean promoRecommended = currentOfficerScore >= 85;
        if (tvPromoStatus != null) {
            tvPromoStatus.setText(promoRecommended ? (isKannada ? "ಶಿಫಾರಸು ಮಾಡಲಾಗಿದೆ" : "RECOMMENDED") : (isKannada ? "ಶಿಫಾರಸು ಮಾಡಲಾಗಿಲ್ಲ" : "NOT RECOMMENDED"));
            tvPromoStatus.setTextColor(ContextCompat.getColor(getContext(), promoRecommended ? R.color.green_accent : R.color.severity_critical));
        }

        if (tvFact1 != null) {
            tvFact1.setText(String.format("%.0f%%", currentOfficerScore));
        }
        if (tvFact2 != null) {
            tvFact2.setText(String.format("%.0f%%", Math.min(100.0, currentOfficerScore + 3.0)));
        }
        if (tvFact3 != null) {
            tvFact3.setText(String.format("%.0f%%", Math.max(0.0, currentOfficerScore - 2.0)));
        }

        if (tvRemark != null) {
            String translatedName = isKannada ? TranslationUtils.translate(currentOfficerName, true) : currentOfficerName;
            String remark = isKannada ?
                "\"ಅಧಿಕಾರಿ " + translatedName + " ಅವರು ಅತ್ಯುತ್ತಮ ಕಾರ್ಯಕ್ಷಮತೆ, ಹೆಚ್ಚಿನ ವಿಶ್ವಾಸಾರ್ಹತೆ ಮತ್ತು ಅತ್ಯುತ್ತಮ ಸಾರ್ವಜನಿಕ ಸೇವೆಯನ್ನು ಪ್ರದರ್ಶಿಸುತ್ತಾರೆ.\"" :
                "\"Officer " + translatedName + " demonstrates outstanding performance, high reliability, and excellent public service.\"";
            tvRemark.setText(remark);
        }

        TextView tvLeaderboardRowYou = view.findViewById(R.id.tvLeaderboardRowYou);
        if (tvLeaderboardRowYou != null && isDataLoaded) {
            String nameDisp = isKannada ? TranslationUtils.translate(currentOfficerName, true) : currentOfficerName;
            tvLeaderboardRowYou.setText(currentOfficerRank + ". " + nameDisp + " (" + (isKannada ? "ನೀವು" : "You") + ") - " + String.format("%.0f%%", currentOfficerScore));
        }
    }

    private void updateTabsUI(View view, int mode) {
        if (view == null) return;

        TextView tabOverview = view.findViewById(R.id.tabOverview);
        TextView tabWeekly = view.findViewById(R.id.tabWeekly);
        TextView tabMonthly = view.findViewById(R.id.tabMonthly);

        if (tabOverview == null || tabWeekly == null || tabMonthly == null) return;

        if (mode == 0) {
            highlightTab(tabOverview);
            dimTab(tabWeekly);
            dimTab(tabMonthly);
        } else if (mode == 1) {
            highlightTab(tabWeekly);
            dimTab(tabOverview);
            dimTab(tabMonthly);
        } else {
            highlightTab(tabMonthly);
            dimTab(tabOverview);
            dimTab(tabWeekly);
        }
    }

    private void loadPerformanceData(final View view) {
        if (getActivity() == null) return;
        final MainActivity mainActivity = (MainActivity) getActivity();
        mainActivity.showServerLoading("Retrieving Performance Matrix...");

        android.content.SharedPreferences prefs = getActivity().getSharedPreferences("ParkVisionPrefs", Context.MODE_PRIVATE);
        final String badgeId = prefs.getString("last_badge_id", "");

        NetworkClient.getInstance().getOfficers(new NetworkClient.ApiCallback() {
            @Override
            public void onSuccess(final String response) {
                if (getActivity() == null) return;
                mainActivity.hideServerLoading();
                try {
                    JSONArray arr = new JSONArray(response);
                    java.util.List<JSONObject> officerList = new java.util.ArrayList<>();
                    for (int i = 0; i < arr.length(); i++) {
                        officerList.add(arr.getJSONObject(i));
                    }

                    // Sort by performance_score descending
                    java.util.Collections.sort(officerList, new java.util.Comparator<JSONObject>() {
                        @Override
                        public int compare(JSONObject o1, JSONObject o2) {
                            double s1 = o1.optDouble("performance_score", 0.0);
                            double s2 = o2.optDouble("performance_score", 0.0);
                            return Double.compare(s2, s1);
                        }
                    });

                    int userRank = -1;
                    double userScore = 92.0;
                    String userName = "Arjun";

                    for (int i = 0; i < officerList.size(); i++) {
                        JSONObject obj = officerList.get(i);
                        String dbFirebaseUid = obj.optString("firebase_uid", "");
                        if (badgeId.equalsIgnoreCase(dbFirebaseUid)) {
                            userRank = i + 1;
                            userScore = obj.optDouble("performance_score", 92.0);
                            userName = obj.optString("name", "Arjun");
                            break;
                        }
                    }

                    if (userRank == -1) {
                        userRank = officerList.size() + 1;
                        userScore = 92.0;
                        userName = badgeId;
                    }

                    currentOfficerName = userName;
                    currentOfficerScore = userScore <= 10.0 ? userScore * 10.0 : userScore;
                    currentOfficerRank = userRank;
                    isDataLoaded = true;

                    android.content.SharedPreferences prefs = getActivity().getSharedPreferences("ParkVisionPrefs", Context.MODE_PRIVATE);
                    boolean isKannada = "kn".equals(prefs.getString("app_language", "en"));

                    // Bind leaderboard rows
                    TextView tvRow1 = view.findViewById(R.id.tvLeaderboardRow1);
                    TextView tvRow2 = view.findViewById(R.id.tvLeaderboardRow2);
                    TextView tvRow3 = view.findViewById(R.id.tvLeaderboardRow3);
                    TextView tvRowYou = view.findViewById(R.id.tvLeaderboardRowYou);

                    if (officerList.size() > 0 && tvRow1 != null) {
                        JSONObject obj = officerList.get(0);
                        String name = obj.getString("name");
                        double score = obj.optDouble("performance_score", 0.0);
                        double scorePct = score <= 10.0 ? score * 10.0 : score;
                        tvRow1.setText("1. " + (isKannada ? TranslationUtils.translate(name, true) : name) + " - " + String.format("%.0f%%", scorePct));
                    }
                    if (officerList.size() > 1 && tvRow2 != null) {
                        JSONObject obj = officerList.get(1);
                        String name = obj.getString("name");
                        double score = obj.optDouble("performance_score", 0.0);
                        double scorePct = score <= 10.0 ? score * 10.0 : score;
                        tvRow2.setText("2. " + (isKannada ? TranslationUtils.translate(name, true) : name) + " - " + String.format("%.0f%%", scorePct));
                    }
                    if (officerList.size() > 2 && tvRow3 != null) {
                        JSONObject obj = officerList.get(2);
                        String name = obj.getString("name");
                        double score = obj.optDouble("performance_score", 0.0);
                        double scorePct = score <= 10.0 ? score * 10.0 : score;
                        tvRow3.setText("3. " + (isKannada ? TranslationUtils.translate(name, true) : name) + " - " + String.format("%.0f%%", scorePct));
                    }

                    if (tvRowYou != null) {
                        String nameDisp = isKannada ? TranslationUtils.translate(userName, true) : userName;
                        tvRowYou.setText(userRank + ". " + nameDisp + " (" + (isKannada ? "ನೀವು" : "You") + ") - " + String.format("%.0f%%", currentOfficerScore));
                    }

                    // Update leaderboard rank status
                    TextView tvLeaderboardCurrentRank = view.findViewById(R.id.tvLeaderboardCurrentRank);
                    if (tvLeaderboardCurrentRank != null) {
                        tvLeaderboardCurrentRank.setText(isKannada ? "ಪ್ರಸ್ತುತ ಶ್ರೇಣಿ: #" + userRank : "Current Rank: #" + userRank);
                    }

                    bindDynamicData(view);

                } catch (Exception e) {
                    Log.e("PerformanceFragment", "Error loading leaderboard: " + e.getMessage());
                }
            }

            @Override
            public void onFailure(String error) {
                Log.e("PerformanceFragment", "Failed to fetch officers: " + error);
                if (getActivity() != null) {
                    mainActivity.hideServerLoading();
                    Toast.makeText(getActivity(), "Failed to retrieve performance leaderboard from server.", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }
}
