package com.example.parkvision;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import org.json.JSONArray;
import org.json.JSONObject;
import android.util.Log;

public class PerformanceFragment extends Fragment {

    private RadarChartView radarChartView;
    private TextView tabOverview;
    private TextView tabWeekly;
    private TextView tabMonthly;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_performance, container, false);

        radarChartView = view.findViewById(R.id.radarChartView);
        tabOverview = view.findViewById(R.id.tabOverview);
        tabWeekly = view.findViewById(R.id.tabWeekly);
        tabMonthly = view.findViewById(R.id.tabMonthly);

        // Bind default radar values (from SQLite or hardcoded prototype matches)
        float[] overviewData = {0.85f, 0.96f, 0.92f, 0.94f, 0.88f};
        radarChartView.setPerformanceValues(overviewData);

        // Tab selection logic
        tabOverview.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                highlightTab(tabOverview);
                dimTab(tabWeekly);
                dimTab(tabMonthly);
                radarChartView.setPerformanceValues(new float[]{0.85f, 0.96f, 0.92f, 0.94f, 0.88f});
            }
        });

        tabWeekly.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                highlightTab(tabWeekly);
                dimTab(tabOverview);
                dimTab(tabMonthly);
                radarChartView.setPerformanceValues(new float[]{0.75f, 0.88f, 0.90f, 0.82f, 0.85f});
                Toast.makeText(getActivity(), "Loaded Weekly Analytics", Toast.LENGTH_SHORT).show();
            }
        });

        tabMonthly.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                highlightTab(tabMonthly);
                dimTab(tabOverview);
                dimTab(tabWeekly);
                radarChartView.setPerformanceValues(new float[]{0.92f, 0.98f, 0.95f, 0.96f, 0.94f});
                Toast.makeText(getActivity(), "Loaded Monthly Analytics", Toast.LENGTH_SHORT).show();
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

            if (tvPerformanceScoreLabel != null) tvPerformanceScoreLabel.setText("ಕಾರ್ಯಕ್ಷಮತೆಯ ಸ್ಕೋರ್ 92%");
            if (tvPerformanceRankLabel != null) tvPerformanceRankLabel.setText("ಶ್ರೇಣಿ 4 ನೇ (ಅತ್ಯುತ್ತಮ)");
            if (tvBadgesTitle != null) tvBadgesTitle.setText("ಅನ್‌ಲಾಕ್ ಮಾಡಲಾದ ಬ್ಯಾಡ್ಜ್‌ಗಳು");
            if (tvBadgeRapidLabel != null) tvBadgeRapidLabel.setText("ರಾಪಿಡ್ ರೆಸ್ಪಾಂಡರ್\n(ಅನ್‌ಲಾಕ್ ಆಗಿದೆ)");
            if (tvBadgeReliableLabel != null) tvBadgeReliableLabel.setText("ವಿಶ್ವಾಸಾರ್ಹ ಅಧಿಕಾರಿ\n(ಅನ್‌ಲಾಕ್ ಆಗಿದೆ)");
            if (tvBadgeDutyLabel != null) tvBadgeDutyLabel.setText("ಡ್ಯೂಟಿ ಚಾಂಪಿಯನ್\n(ಲಾಕ್ ಆಗಿದೆ)");
            if (tvBadgeProgressLabel != null) tvBadgeProgressLabel.setText("ಎಲೈಟ್ ಆಫೀಸರ್ ಬ್ಯಾಡ್ಜ್ ಪ್ರಗತಿ");
            if (tvBadgeProgressMissions != null) tvBadgeProgressMissions.setText("80 / 100 ಮಿಷನ್‌ಗಳು");

            if (tvLeaderboardTitle != null) tvLeaderboardTitle.setText("ಬಹುಮಾನಗಳ ಲೀಡರ್‌ಬೋರ್ಡ್");
            if (tvLeaderboardRankDetailsLabel != null) tvLeaderboardRankDetailsLabel.setText("ಶ್ರೇಣಿ ವಿವರಗಳು");
            if (tvLeaderboardCurrentRank != null) tvLeaderboardCurrentRank.setText("ಪ್ರಸ್ತುತ ಶ್ರೇಣಿ: #5");
            if (tvLeaderboardRow1 != null) tvLeaderboardRow1.setText("1. ಇನ್ಸ್ಪೆಕ್ಟರ್ ಅಜಯ್ - 98%");
            if (tvLeaderboardRow2 != null) tvLeaderboardRow2.setText("2. ಅಧಿಕಾರಿ ರೋಹಿತ್ - 95%");
            if (tvLeaderboardRow3 != null) tvLeaderboardRow3.setText("3. ಇನ್ಸ್ಪೆಕ್ಟರ್ ನೇಹಾ - 94%");
            if (tvLeaderboardRowYou != null) tvLeaderboardRowYou.setText("5. ಅಧಿಕಾರಿ ಅರ್ಜುನ್ (ನೀವು) - 92%");

            if (tvAwardsTitle != null) tvAwardsTitle.setText("ಗಳಿಸಿದ ಪ್ರಶಸ್ತಿಗಳು");
            if (tvAwardsDesc != null) tvAwardsDesc.setText("⚡ ಅತ್ಯುತ್ತಮ ಪ್ರತಿಕ್ರಿಯೆಗಾರ (ವೇಗದ ರವಾನೆ ಪ್ರತಿಕ್ರಿಯೆಗಳು)\n⏱ ವೇಗವಾಗಿ ಆಗಮನ (ತಕ್ಷಣದ ಇಟಿಎ ಕ್ಲಿಯರೆನ್ಸ್)\n🌟 ಉನ್ನತ ಪ್ರದರ್ಶನಕಾರ (ಗಂಭೀರ ಹಾಟ್‌ಸ್ಪಾಟ್‌ಗಳನ್ನು ತೆರವುಗೊಳಿಸಲಾಗಿದೆ)");

            if (tvCopilotTitle != null) tvCopilotTitle.setText("AI ಕೋಪೈಲಟ್ ಶಿಫಾರಸು");
            if (tvPromotionStatusLabel != null) tvPromotionStatusLabel.setText("ಬಡ್ತಿ ಸ್ಥಿತಿ");
            if (tvPromotionStatus != null) tvPromotionStatus.setText("ಶಿಫಾರಸು ಮಾಡಲಾಗಿದೆ");
            if (tvEvaluationFactorsTitle != null) tvEvaluationFactorsTitle.setText("ಮೌಲ್ಯಮಾಪನ ಅಂಶಗಳು");
            if (tvFactor1Label != null) tvFactor1Label.setText("✓ ಕಾರ್ಯಕ್ಷಮತೆಯ ಸ್ಕೋರ್");
            if (tvFactor2Label != null) tvFactor2Label.setText("✓ ವಿಶ್ವಾಸಾರ್ಹತೆಯ ಸ್ಕೋರ್");
            if (tvFactor3Label != null) tvFactor3Label.setText("✓ ಪೂರ್ಣಗೊಳಿಸುವಿಕೆ ದರ");

            if (tvRemarkTitle != null) tvRemarkTitle.setText("AI ಹೇಳಿಕೆ");
            if (tvRemarkDesc != null) tvRemarkDesc.setText("\"ಅಧಿಕಾರಿ ಅರ್ಜುನ್ ಅವರು ಅತ್ಯುತ್ತಮ ಕಾರ್ಯಕ್ಷಮತೆ, ಹೆಚ್ಚಿನ ವಿಶ್ವಾಸಾರ್ಹತೆ ಮತ್ತು ಅತ್ಯುತ್ತಮ ಸಾರ್ವಜನಿಕ ಸೇವೆಯನ್ನು ಪ್ರದರ್ಶಿಸುತ್ತಾರೆ.\"");
        } else {
            if (tvPerformanceTitle != null) tvPerformanceTitle.setText("Performance");
            tabOverview.setText("Overview");
            tabWeekly.setText("Weekly");
            tabMonthly.setText("Monthly");

            if (tvPerformanceScoreLabel != null) tvPerformanceScoreLabel.setText("Performance Score 92%");
            if (tvPerformanceRankLabel != null) tvPerformanceRankLabel.setText("Rank 4th (Outstanding)");
            if (tvBadgesTitle != null) tvBadgesTitle.setText("Badges Unlocked");
            if (tvBadgeRapidLabel != null) tvBadgeRapidLabel.setText("Rapid Responder\n(UNLOCKED)");
            if (tvBadgeReliableLabel != null) tvBadgeReliableLabel.setText("Reliable Officer\n(UNLOCKED)");
            if (tvBadgeDutyLabel != null) tvBadgeDutyLabel.setText("Duty Champion\n(LOCKED)");
            if (tvBadgeProgressLabel != null) tvBadgeProgressLabel.setText("Elite Officer Badge Progress");
            if (tvBadgeProgressMissions != null) tvBadgeProgressMissions.setText("80 / 100 Missions");

            if (tvLeaderboardTitle != null) tvLeaderboardTitle.setText("Rewards Leaderboard");
            if (tvLeaderboardRankDetailsLabel != null) tvLeaderboardRankDetailsLabel.setText("Rank Details");
            if (tvLeaderboardCurrentRank != null) tvLeaderboardCurrentRank.setText("Current Rank: #5");
            if (tvLeaderboardRow1 != null) tvLeaderboardRow1.setText("1. Inspector Ajay - 98%");
            if (tvLeaderboardRow2 != null) tvLeaderboardRow2.setText("2. Officer Rohit - 95%");
            if (tvLeaderboardRow3 != null) tvLeaderboardRow3.setText("3. Inspector Neha - 94%");
            if (tvLeaderboardRowYou != null) tvLeaderboardRowYou.setText("5. Officer Arjun (You) - 92%");

            if (tvAwardsTitle != null) tvAwardsTitle.setText("Awards Earned");
            if (tvAwardsDesc != null) tvAwardsDesc.setText("⚡ Best Responder (Fast dispatch responses)\n⏱ Fastest Arrival (Immediate ETA clearances)\n🌟 Top Performer (Critical hotspots cleared)");

            if (tvCopilotTitle != null) tvCopilotTitle.setText("AI Copilot Recommendation");
            if (tvPromotionStatusLabel != null) tvPromotionStatusLabel.setText("Promotion Status");
            if (tvPromotionStatus != null) tvPromotionStatus.setText("RECOMMENDED");
            if (tvEvaluationFactorsTitle != null) tvEvaluationFactorsTitle.setText("Evaluation Factors");
            if (tvFactor1Label != null) tvFactor1Label.setText("✓ Performance Score");
            if (tvFactor2Label != null) tvFactor2Label.setText("✓ Reliability Score");
            if (tvFactor3Label != null) tvFactor3Label.setText("✓ Completion Rate");

            if (tvRemarkTitle != null) tvRemarkTitle.setText("AI Remark");
            if (tvRemarkDesc != null) tvRemarkDesc.setText("\"Officer Arjun demonstrates outstanding performance, high reliability, and excellent public service.\"");
        }
    }

    private void loadPerformanceData(final View view) {
        if (getActivity() == null) return;

        android.content.SharedPreferences prefs = getActivity().getSharedPreferences("ParkVisionPrefs", Context.MODE_PRIVATE);
        final String badgeId = prefs.getString("last_badge_id", "BTP-9482");
        final boolean isKannada = "kn".equals(prefs.getString("app_language", "en"));

        NetworkClient.getInstance().getLeaderboard(new NetworkClient.ApiCallback() {
            @Override
            public void onSuccess(String response) {
                try {
                    JSONArray arr = new JSONArray(response);
                    int userRank = -1;
                    double userScore = 9.4; // fallback
                    
                    // Bind leaderboard rows
                    TextView tvRow1 = view.findViewById(R.id.tvLeaderboardRow1);
                    TextView tvRow2 = view.findViewById(R.id.tvLeaderboardRow2);
                    TextView tvRow3 = view.findViewById(R.id.tvLeaderboardRow3);
                    TextView tvRowYou = view.findViewById(R.id.tvLeaderboardRowYou);

                    if (arr.length() > 0 && tvRow1 != null) {
                        JSONObject obj = arr.getJSONObject(0);
                        String name = obj.getString("name");
                        double score = obj.getDouble("performance_score");
                        tvRow1.setText("1. " + (isKannada ? TranslationUtils.translate(name, true) : name) + " - " + String.format("%.0f%%", score * 10));
                    }
                    if (arr.length() > 1 && tvRow2 != null) {
                        JSONObject obj = arr.getJSONObject(1);
                        String name = obj.getString("name");
                        double score = obj.getDouble("performance_score");
                        tvRow2.setText("2. " + (isKannada ? TranslationUtils.translate(name, true) : name) + " - " + String.format("%.0f%%", score * 10));
                    }
                    if (arr.length() > 2 && tvRow3 != null) {
                        JSONObject obj = arr.getJSONObject(2);
                        String name = obj.getString("name");
                        double score = obj.getDouble("performance_score");
                        tvRow3.setText("3. " + (isKannada ? TranslationUtils.translate(name, true) : name) + " - " + String.format("%.0f%%", score * 10));
                    }

                    // Find current officer in leaderboard
                    for (int i = 0; i < arr.length(); i++) {
                        JSONObject obj = arr.getJSONObject(i);
                        if (badgeId.equalsIgnoreCase(obj.getString("badge_id"))) {
                            userRank = i + 1;
                            userScore = obj.getDouble("performance_score");
                            String name = obj.getString("name");
                            if (tvRowYou != null) {
                                tvRowYou.setText((i + 1) + ". " + (isKannada ? TranslationUtils.translate(name, true) : name) + " (" + (isKannada ? "ನೀವು" : "You") + ") - " + String.format("%.0f%%", userScore * 10));
                            }
                            break;
                        }
                    }

                    // If not found in top 10 list, append at the end
                    if (userRank == -1) {
                        userRank = arr.length() + 1;
                        if (tvRowYou != null) {
                            tvRowYou.setText(userRank + ". " + badgeId + " (" + (isKannada ? "ನೀವು" : "You") + ") - " + String.format("%.0f%%", userScore * 10));
                        }
                    }

                    // Update Performance score label
                    TextView tvPerformanceScoreLabel = view.findViewById(R.id.tvPerformanceScoreLabel);
                    if (tvPerformanceScoreLabel != null) {
                        String scoreText = isKannada ? "ಕಾರ್ಯಕ್ಷಮತೆಯ ಸ್ಕೋರ್ " + String.format("%.0f%%", userScore * 10) : "Performance Score " + String.format("%.0f%%", userScore * 10);
                        tvPerformanceScoreLabel.setText(scoreText);
                    }

                    // Update Rank Label
                    TextView tvPerformanceRankLabel = view.findViewById(R.id.tvPerformanceRankLabel);
                    if (tvPerformanceRankLabel != null) {
                        String ordinal;
                        if (isKannada) {
                            ordinal = userRank + " ನೇ (ಅತ್ಯುತ್ತಮ)";
                        } else {
                            if (userRank == 1) ordinal = "1st";
                            else if (userRank == 2) ordinal = "2nd";
                            else if (userRank == 3) ordinal = "3rd";
                            else ordinal = userRank + "th";
                            ordinal = "Rank " + ordinal + " (Outstanding)";
                        }
                        tvPerformanceRankLabel.setText(ordinal);
                    }

                    // Update leaderboard rank status
                    TextView tvLeaderboardCurrentRank = view.findViewById(R.id.tvLeaderboardCurrentRank);
                    if (tvLeaderboardCurrentRank != null) {
                        tvLeaderboardCurrentRank.setText(isKannada ? "ಪ್ರಸ್ತುತ ಶ್ರೇಣಿ: #" + userRank : "Current Rank: #" + userRank);
                    }

                    // Dynamically scale radar chart values based on user's actual score ratio
                    float scale = (float) (userScore / 9.4);
                    if (scale > 1.0f) scale = 1.0f;
                    float[] dynamicData = {0.85f * scale, 0.96f * scale, 0.92f * scale, 0.94f * scale, 0.88f * scale};
                    if (radarChartView != null) {
                        radarChartView.setPerformanceValues(dynamicData);
                    }

                } catch (Exception e) {
                    Log.e("PerformanceFragment", "Error loading leaderboard: " + e.getMessage());
                }
            }

            @Override
            public void onFailure(String error) {
                Log.e("PerformanceFragment", "Failed to fetch leaderboard: " + error);
            }
        });
    }
}
