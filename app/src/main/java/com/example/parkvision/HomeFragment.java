package com.example.parkvision;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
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

        // AI Insights Portal Trigger (Screen 9)
        view.findViewById(R.id.btnAIInsights).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showAIInsightsDialog();
            }
        });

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

        TextView tvBrandTitle = view.findViewById(R.id.tvBrandTitle);
        TextView tvDutyStatusLabel = view.findViewById(R.id.tvDutyStatusLabel);
        TextView tvOfficerName = view.findViewById(R.id.tvOfficerName);
        TextView tvAlertHeader = view.findViewById(R.id.tvAlertHeader);
        TextView tvAlertLocationLabel = view.findViewById(R.id.tvAlertLocationLabel);
        TextView tvAlertSeverityLabel = view.findViewById(R.id.tvAlertSeverityLabel);
        TextView tvTodayOverviewLabel = view.findViewById(R.id.tvTodayOverviewLabel);
        TextView tvViewAllOverview = view.findViewById(R.id.tvViewAllOverview);
        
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

        TextView tvAIInsightsTitle = view.findViewById(R.id.tvAIInsightsTitle);
        TextView tvAIInsightsDesc = view.findViewById(R.id.tvAIInsightsDesc);
        
        int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        String greeting;

        if (isKannada) {
            if (hour >= 0 && hour < 12) greeting = "ಶುಭೋದಯ,";
            else if (hour >= 12 && hour < 17) greeting = "ಶುಭ ಅಪರಾಹ್ನ,";
            else if (hour >= 17 && hour < 22) greeting = "ಶುಭ ಸಂಜೆ,";
            else greeting = "ಶುಭ ರಾತ್ರಿ,";

            if (tvOfficerName != null) tvOfficerName.setText("ಅಧಿಕಾರಿ ಅರ್ಜುನ್");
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
            if (tvStatsLabel4 != null) tvStatsLabel4.setText("ಕಾರ್ಯಕ್ಷಮತೆ");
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

            if (tvOfficerName != null) tvOfficerName.setText("Officer Arjun");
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
            if (tvStatsLabel4 != null) tvStatsLabel4.setText("Performance");
            if (tvStatsTime4 != null) tvStatsTime4.setText("Today");

            if (tvQuickActionsLabel != null) tvQuickActionsLabel.setText("Quick Actions");
            if (tvQuickAction1 != null) tvQuickAction1.setText("Current Mission");
            if (tvQuickAction2 != null) tvQuickAction2.setText("Nearby Hotspots");
            if (tvQuickAction3 != null) tvQuickAction3.setText("Performance");
            if (tvQuickAction4 != null) tvQuickAction4.setText("History");

            if (tvAIInsightsTitle != null) tvAIInsightsTitle.setText("View AI Insights Portal");
            if (tvAIInsightsDesc != null) tvAIInsightsDesc.setText("Analyze peak violation hours and vehicle risk statistics.");
        }

        if (tvBrandTitle != null) tvBrandTitle.setText(isKannada ? "ಪಾರ್ಕ್‌ವಿಷನ್ ಎಐ" : "PARKVISION AI");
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
        CardView cardAIInsights = view.findViewById(R.id.btnAIInsights);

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
        
        TextView tvAIInsightsTitle = view.findViewById(R.id.tvAIInsightsTitle);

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

        if ("AVAILABLE".equals(status)) {
            btnStatusAvailable.setBackground(getContext().getDrawable(R.drawable.bg_segmented_selected_green));
            btnStatusAvailable.setTextColor(Color.WHITE);
            btnStatusOffDuty.setBackground(null);
            btnStatusOffDuty.setTextColor(getContext().getColor(R.color.text_dim));
            if (tvDutyStatusLabel != null) {
                tvDutyStatusLabel.setText(isKannada ? "ಕರ್ತವ್ಯ ಸ್ಥಿತಿ: ಲಭ್ಯವಿದೆ" : "Duty Status: AVAILABLE");
                tvDutyStatusLabel.setTextColor(getContext().getColor(R.color.green_accent));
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

    private void updateDutyStatus(String status) {
        if (getContext() == null || getActivity() == null) return;
        SharedPreferences prefs = getActivity().getSharedPreferences("ParkVisionPrefs", Context.MODE_PRIVATE);
        boolean isKannada = "kn".equals(prefs.getString("app_language", "en"));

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

        String localizedStatus = "AVAILABLE".equals(status) ? 
                (isKannada ? "ಲಭ್ಯವಿದೆ" : "AVAILABLE") : 
                (isKannada ? "ಕರ್ತವ್ಯದಿಂದ ಹೊರಗೆ" : "OFF DUTY");

        String toastMsg = isKannada ? "ಸ್ಥಿತಿ ನವೀಕರಿಸಲಾಗಿದೆ: " + localizedStatus : "Status updated to " + status;
        Toast.makeText(mainActivity, toastMsg, Toast.LENGTH_SHORT).show();
    }

    private void showAIInsightsDialog() {
        if (getContext() == null || getActivity() == null) return;
        SharedPreferences prefs = getActivity().getSharedPreferences("ParkVisionPrefs", Context.MODE_PRIVATE);
        boolean isKannada = "kn".equals(prefs.getString("app_language", "en"));

        AlertDialog.Builder builder = new AlertDialog.Builder(getContext(), android.R.style.Theme_DeviceDefault_Dialog_NoActionBar);
        
        TextView title = new TextView(getContext());
        title.setText(isKannada ? "🧠 AI ಸಂಚಾರ ಒಳನೋಟಗಳ ಪೋರ್ಟಲ್" : "🧠 AI Traffic Insights Portal");
        title.setTextSize(18f);
        title.setTextColor(Color.WHITE);
        title.setTypeface(null, android.graphics.Typeface.BOLD);
        title.setPadding(60, 60, 60, 20);

        TextView content = new TextView(getContext());
        if (isKannada) {
            content.setText(
                    "• ಗರಿಷ್ಠ ಉಲ್ಲಂಘನೆಯ ಸಮಯ:\n  ಸಂಜೆ 5 PM - 7 PM (ಸಂಚಾರ ದಟ್ಟಣೆ ಹೆಚ್ಚು)\n\n" +
                    "• ಹೆಚ್ಚು ಸಮಸ್ಯಾತ್ಮಕ ವಾಹನ:\n  ಭಾರೀ ಡಬಲ್ ಡೆಕ್ಕರ್ ಬಸ್ (ಲೇನ್ ತಡೆ)\n\n" +
                    "• ಸಾಮಾನ್ಯ ಉಲ್ಲಂಘನೆ:\n  ಮುಖ್ಯ ರಸ್ತೆಯಲ್ಲಿ ಪಾರ್ಕಿಂಗ್\n\n" +
                    "• ಅತ್ಯಧಿಕ ಅಪಾಯದ ಜಂಕ್ಷನ್:\n  ಕೆ ಆರ್ ಮಾರ್ಕೆಟ್ ಜಂಕ್ಷನ್ (ತೀವ್ರತೆಯ ಸ್ಕೋರ್: 920)"
            );
        } else {
            content.setText(
                    "• Peak Violation Time:\n  5 PM - 7 PM (Traffic Congestion High)\n\n" +
                    "• Most Problematic Vehicle:\n  Heavy Double-Decker Bus (Lane Blockage)\n\n" +
                    "• Common Violation:\n  Parking on Arterial Main Road\n\n" +
                    "• Highest Risk Junction:\n  KR Market Junction (Severity Score: 920)"
            );
        }
        content.setTextSize(14f);
        content.setTextColor(getContext().getColor(R.color.text_secondary));
        content.setPadding(60, 20, 60, 60);
        content.setLineSpacing(6, 1);

        LinearLayout layout = new LinearLayout(getContext());
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setBackgroundColor(getContext().getColor(R.color.bg_card));
        layout.addView(title);
        layout.addView(content);

        builder.setView(layout);
        builder.setPositiveButton(isKannada ? "ಮುಚ್ಚಿ" : "Dismiss", null);
        builder.show();
    }

    private void loadDatabaseData() {
        if (getContext() == null || mainActivity == null) return;
        DatabaseHelper db = mainActivity.getDbHelper();

        String resolved = db.getPerformanceValue("violations_resolved");
        tvStatsResolved.setText(resolved);
        tvCompletedCount.setText(String.valueOf(Integer.parseInt(resolved) / 2 + 1));
        tvStatsReliability.setText("95%");
        tvStatsResponse.setText("92%");

        updateDutyStatusUI(mainActivity.isOnDuty() ? "AVAILABLE" : "OFF DUTY");

        if (mainActivity.getActiveAssignment() == null || !mainActivity.isOnDuty()) {
            cardAIAlert.setVisibility(View.GONE);
        } else {
            cardAIAlert.setVisibility(View.VISIBLE);
        }
    }
}
