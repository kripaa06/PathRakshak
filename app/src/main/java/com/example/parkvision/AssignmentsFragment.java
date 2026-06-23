package com.example.parkvision;

import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import android.graphics.Color;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.cardview.widget.CardView;
import androidx.fragment.app.Fragment;

public class AssignmentsFragment extends Fragment {

    private MainActivity mainActivity;

    // Tab switcher layout variables
    private com.google.android.material.tabs.TabLayout tabLayoutAssignments;
    private View containerActiveMission;
    private View containerHistory;
    private LinearLayout layoutHistoryItems;

    // View Containers for state machine
    private LinearLayout layoutNoActive;
    private ScrollView layoutBriefing;
    private RelativeLayout layoutNavigation;
    private LinearLayout layoutCompleted;

    // Briefing elements
    private TextView tvBriefingMissionNum;
    private TextView tvBriefingLocationName;
    private TextView tvBriefingReport;
    private Button btnAccept;
    private Button btnDecline;

    // Navigation elements
    private TextView tvNavLocationName;
    private TextView tvNavStats;
    private InteractiveMapView mapViewNav;
    private Button btnReachedLocation;

    // Completed elements
    private Button btnBackHome;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_assignments, container, false);
        mainActivity = (MainActivity) getActivity();

        layoutNoActive = view.findViewById(R.id.layoutNoActive);
        layoutBriefing = view.findViewById(R.id.layoutBriefing);
        layoutNavigation = view.findViewById(R.id.layoutNavigation);
        layoutCompleted = view.findViewById(R.id.layoutCompleted);

        // Briefing binds
        tvBriefingMissionNum = view.findViewById(R.id.tvBriefingMissionNum);
        tvBriefingLocationName = view.findViewById(R.id.tvBriefingLocationName);
        tvBriefingReport = view.findViewById(R.id.tvBriefingReport);
        btnAccept = view.findViewById(R.id.btnAccept);
        btnDecline = view.findViewById(R.id.btnDecline);

        // Navigation binds
        tvNavLocationName = view.findViewById(R.id.tvNavLocationName);
        tvNavStats = view.findViewById(R.id.tvNavStats);
        mapViewNav = view.findViewById(R.id.mapViewNav);
        btnReachedLocation = view.findViewById(R.id.btnReachedLocation);

        // Completed binds
        btnBackHome = view.findViewById(R.id.btnBackHome);

        // Tab switcher binds
        tabLayoutAssignments = view.findViewById(R.id.tabLayoutAssignments);
        containerActiveMission = view.findViewById(R.id.containerActiveMission);
        containerHistory = view.findViewById(R.id.containerHistory);
        layoutHistoryItems = view.findViewById(R.id.layoutHistoryItems);

        if (tabLayoutAssignments != null) {
            tabLayoutAssignments.addOnTabSelectedListener(new com.google.android.material.tabs.TabLayout.OnTabSelectedListener() {
                @Override
                public void onTabSelected(com.google.android.material.tabs.TabLayout.Tab tab) {
                    if (tab.getPosition() == 0) {
                        if (containerActiveMission != null) containerActiveMission.setVisibility(View.VISIBLE);
                        if (containerHistory != null) containerHistory.setVisibility(View.GONE);
                        updateWorkflowState();
                    } else {
                        if (containerActiveMission != null) containerActiveMission.setVisibility(View.GONE);
                        if (containerHistory != null) containerHistory.setVisibility(View.VISIBLE);
                        loadAssignmentsHistory();
                    }
                }

                @Override
                public void onTabUnselected(com.google.android.material.tabs.TabLayout.Tab tab) {}

                @Override
                public void onTabReselected(com.google.android.material.tabs.TabLayout.Tab tab) {}
            });
        }

        // Initialize state view layout visibility
        updateWorkflowState(view);

        // Setup actions
        if (btnAccept != null) {
            btnAccept.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (mainActivity == null) {
                        mainActivity = (MainActivity) getActivity();
                    }
                    if (mainActivity == null || getContext() == null) return;
                    
                    SharedPreferences prefs = getContext().getSharedPreferences("ParkVisionPrefs", Context.MODE_PRIVATE);
                    int assignmentId = prefs.getInt("current_assignment_id", -1);
                    if (assignmentId == -1) {
                        Toast.makeText(getContext(), "Error: No active assignment ID found", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    btnAccept.setEnabled(false);
                    NetworkClient.getInstance().acceptAssignment(assignmentId, new NetworkClient.ApiCallback() {
                        @Override
                        public void onSuccess(String response) {
                            if (btnAccept != null) btnAccept.setEnabled(true);
                            mainActivity.setAssignmentAccepted(true);
                            mainActivity.setNavigating(true);
                            updateWorkflowState();
                            Toast.makeText(mainActivity, "AI Mission Accepted. Initiating route.", Toast.LENGTH_SHORT).show();
                        }

                        @Override
                        public void onFailure(String error) {
                            if (btnAccept != null) btnAccept.setEnabled(true);
                            Toast.makeText(mainActivity, "Failed to accept mission: " + error, Toast.LENGTH_LONG).show();
                        }
                    });
                }
            });
        }

        if (btnDecline != null) {
            btnDecline.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    showDeclineDialog();
                }
            });
        }

        if (btnReachedLocation != null) {
            btnReachedLocation.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    // Switch to Completed screen
                    if (layoutNavigation != null) layoutNavigation.setVisibility(View.GONE);
                    if (layoutCompleted != null) layoutCompleted.setVisibility(View.VISIBLE);
                }
            });
        }

        if (btnBackHome != null) {
            btnBackHome.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (mainActivity == null) {
                        mainActivity = (MainActivity) getActivity();
                    }
                    if (mainActivity == null || getContext() == null) return;

                    SharedPreferences prefs = getContext().getSharedPreferences("ParkVisionPrefs", Context.MODE_PRIVATE);
                    int assignmentId = prefs.getInt("current_assignment_id", -1);
                    if (assignmentId == -1) {
                        Toast.makeText(getContext(), "Error: No active assignment ID found to complete", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    final int finalAssignmentId = assignmentId;
                    InteractiveMapView.Hotspot active = mainActivity.getActiveAssignment();
                    final String location = active != null ? active.name : "Unknown Hotspot";
                    final int severity = active != null ? (int) (active.impactScore * 100) : 0;

                    btnBackHome.setEnabled(false);
                    NetworkClient.getInstance().completeAssignment(assignmentId, new NetworkClient.ApiCallback() {
                        @Override
                        public void onSuccess(String response) {
                            if (btnBackHome != null) btnBackHome.setEnabled(true);
                            
                            // Save to local history
                            addLocalHistoryItem(finalAssignmentId, location, "completed", severity, null);

                            // Clear state
                            mainActivity.setActiveAssignment(null);
                            mainActivity.setAssignmentAccepted(false);
                            mainActivity.setNavigating(false);
                            
                            // Navigate home
                            mainActivity.navigateToTab(R.id.navigation_home);
                        }

                        @Override
                        public void onFailure(String error) {
                            if (btnBackHome != null) btnBackHome.setEnabled(true);
                            Toast.makeText(mainActivity, "Failed to complete mission: " + error, Toast.LENGTH_LONG).show();
                        }
                    });
                }
            });
        }

        View btnBriefingBack = view.findViewById(R.id.btnBriefingBack);
        if (btnBriefingBack != null) {
            btnBriefingBack.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (mainActivity == null) {
                        mainActivity = (MainActivity) getActivity();
                    }
                    if (mainActivity != null) {
                        mainActivity.navigateToTab(R.id.navigation_home);
                    }
                }
            });
        }

        updateLanguageUI(view);

        return view;
    }

    private void updateWorkflowState() {
        updateWorkflowState(getView());
    }

    private void updateWorkflowState(View rootView) {
        if (rootView == null) return;
        if (getActivity() == null) return;
        
        mainActivity = (MainActivity) getActivity();
        if (mainActivity == null) return;

        InteractiveMapView.Hotspot active = mainActivity.getActiveAssignment();
        SharedPreferences prefs = getActivity().getSharedPreferences("ParkVisionPrefs", Context.MODE_PRIVATE);
        boolean isKannada = "kn".equals(prefs.getString("app_language", "en"));

        // Reset visibility
        if (layoutNoActive != null) layoutNoActive.setVisibility(View.GONE);
        if (layoutBriefing != null) layoutBriefing.setVisibility(View.GONE);
        if (layoutNavigation != null) layoutNavigation.setVisibility(View.GONE);
        if (layoutCompleted != null) layoutCompleted.setVisibility(View.GONE);

        if (active == null) {
            if (layoutNoActive != null) layoutNoActive.setVisibility(View.VISIBLE);
        } else {
            // Calculate distance & ETA dynamically based on active hotspot coordinates vs officer coordinates (12.9740, 77.6050)
            double dist = calculateDistance(12.9740, 77.6050, active.x, active.y);
            if (dist < 0.2) dist = 0.4; // minimum realistic distance
            int eta = (int) Math.round(dist * 3.5);
            if (eta < 1) eta = 1;

            final String distStr = String.format(java.util.Locale.US, "%.1f km", dist);
            final String distStrKn = String.format(java.util.Locale.US, "%.1f ಕಿಮೀ", dist);
            final String etaStr = eta + " min";
            final String etaStrKn = eta + " ನಿಮಿಷ";

            if (mainActivity.isNavigating()) {
                if (layoutNavigation != null) layoutNavigation.setVisibility(View.VISIBLE);
                if (tvNavLocationName != null) {
                    tvNavLocationName.setText(TranslationUtils.translate(active.name, isKannada));
                }
                
                if (tvNavStats != null) {
                    tvNavStats.setText(isKannada ? "ಅಂದಾಜು ಸಮಯ: " + etaStrKn + " | ದೂರ: " + distStrKn : "ETA: " + etaStr + " | Distance: " + distStr);
                }
                TextView tvNavAwayLabel = rootView.findViewById(R.id.tvNavAwayLabel);
                if (tvNavAwayLabel != null) {
                    tvNavAwayLabel.setText(isKannada ? "ನೀವು " + distStrKn + " ದೂರದಲ್ಲಿದ್ದೀರಿ" : "You are " + distStr + " away");
                }

                // Feed details to navigation mini map
                if (mapViewNav != null) {
                    mapViewNav.setHotspots(java.util.Collections.singletonList(active));
                    mapViewNav.setNavigationDestination(active);
                }
            } else {
                if (layoutBriefing != null) layoutBriefing.setVisibility(View.VISIBLE);
                if (tvBriefingLocationName != null) {
                    tvBriefingLocationName.setText(TranslationUtils.translate(active.name, isKannada));
                }

                TextView tvBriefingDistValue = rootView.findViewById(R.id.tvBriefingDistValue);
                if (tvBriefingDistValue != null) {
                    tvBriefingDistValue.setText(isKannada ? distStrKn : distStr);
                }
                TextView tvBriefingEtaValue = rootView.findViewById(R.id.tvBriefingEtaValue);
                if (tvBriefingEtaValue != null) {
                    tvBriefingEtaValue.setText(isKannada ? etaStrKn : etaStr);
                }
                
                String typeTrans = TranslationUtils.translate(active.violationType, isKannada);
                String classLabel = isKannada ? "ವರ್ಗ: " : "Class: ";
                String classTrans = TranslationUtils.translate(active.vehicleType, isKannada);
                if (tvBriefingReport != null) {
                    tvBriefingReport.setText("• " + typeTrans + "\n• " + classLabel + classTrans);
                }
                
                int score = (int) (active.impactScore * 100);
                if (score == 980) score = 920; // KR Market alignment
                int assignmentId = prefs.getInt("current_assignment_id", 105);
                if (tvBriefingMissionNum != null) {
                    tvBriefingMissionNum.setText((isKannada ? "ಮಿಷನ್ #" + assignmentId + " (ತೀವ್ರತೆ: " : "Mission #" + assignmentId + " (Severity: ") + score + ")");
                }

                TextView tvBriefingSeverityBadge = rootView.findViewById(R.id.tvBriefingSeverityBadge);
                if (tvBriefingSeverityBadge != null) {
                    tvBriefingSeverityBadge.setText(TranslationUtils.translate(active.severity, isKannada));
                }
            }
        }
        
        // Also refresh translation strings of static layout views
        updateLanguageUI(rootView);
    }

    private void showDeclineDialog() {
        if (getContext() == null || getActivity() == null) return;
        SharedPreferences prefs = getActivity().getSharedPreferences("ParkVisionPrefs", Context.MODE_PRIVATE);
        boolean isKannada = "kn".equals(prefs.getString("app_language", "en"));

        View dialogView = LayoutInflater.from(getContext()).inflate(R.layout.dialog_decline, null);
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext(), android.R.style.Theme_DeviceDefault_Dialog_NoActionBar);
        builder.setView(dialogView);
        final AlertDialog dialog = builder.create();

        TextView tvDeclineTitle = dialogView.findViewById(R.id.tvDeclineTitle);
        TextView tvDeclineWarning = dialogView.findViewById(R.id.tvDeclineWarning);
        RadioButton rbBusy = dialogView.findViewById(R.id.rbBusy);
        RadioButton rbEmergency = dialogView.findViewById(R.id.rbEmergency);
        RadioButton rbVehicle = dialogView.findViewById(R.id.rbVehicle);
        RadioButton rbAssigned = dialogView.findViewById(R.id.rbAssigned);
        RadioButton rbOther = dialogView.findViewById(R.id.rbOther);
        android.widget.EditText etDeclineReasonOther = dialogView.findViewById(R.id.etDeclineReasonOther);
        Button btnDialogCancel = dialogView.findViewById(R.id.btnDialogCancel);
        Button btnDialogConfirm = dialogView.findViewById(R.id.btnDialogConfirm);
        final RadioGroup rgDeclineReasons = dialogView.findViewById(R.id.rgDeclineReasons);

        if (isKannada) {
            if (tvDeclineTitle != null) tvDeclineTitle.setText("ನೀವು ಈ ನಿಯೋಜನೆಯನ್ನು ಏಕೆ ನಿರಾಕರಿಸುತ್ತಿದ್ದೀರಿ?");
            if (tvDeclineWarning != null) tvDeclineWarning.setText("⚠️ ರವಾನೆಗಳನ್ನು ನಿರಾಕರಿಸುವುದರಿಂದ ನಿಮ್ಮ ಖಾತೆಯನ್ನು ಪರಿಶೀಲಿಸಲಾಗುತ್ತದೆ ಮತ್ತು ನಿಮ್ಮ ವಿಶ್ವಾಸಾರ್ಹತೆಯ ಸ್ಕೋರ್ ಅನ್ನು ಕಡಿಮೆ ಮಾಡುತ್ತದೆ.");
            if (rbBusy != null) rbBusy.setText("ಬೇರೆ ಕೆಲಸದಲ್ಲಿ ಕಾರ್ಯನಿರತರಾಗಿದ್ದಾರೆ");
            if (rbEmergency != null) rbEmergency.setText("ತುರ್ತು ಪರಿಸ್ಥಿತಿ");
            if (rbVehicle != null) rbVehicle.setText("ವಾಹನ ಸಮಸ್ಯೆ");
            if (rbAssigned != null) rbAssigned.setText("ಈಗಾಗಲೇ ನಿಯೋಜಿಸಲಾಗಿದೆ");
            if (rbOther != null) rbOther.setText("ಇತರೆ (ದಯವಿಟ್ಟು ನಿರ್ದಿಷ್ಟಪಡಿಸಿ)");
            if (etDeclineReasonOther != null) etDeclineReasonOther.setHint("ಇಲ್ಲಿ ಕಾರಣವನ್ನು ಟೈಪ್ ಮಾಡಿ...");
            if (btnDialogCancel != null) btnDialogCancel.setText("ರದ್ದುಮಾಡಿ");
            if (btnDialogConfirm != null) btnDialogConfirm.setText("ಸಲ್ಲಿಸಿ");
        }

        btnDialogCancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
            }
        });

        btnDialogConfirm.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int checkedId = rgDeclineReasons.getCheckedRadioButtonId();
                if (checkedId == -1) {
                    Toast.makeText(getContext(), isKannada ? "ದಯವಿಟ್ಟು ಒಂದು ಕಾರಣವನ್ನು ಆಯ್ಕೆಮಾಡಿ." : "Please select a justification reason.", Toast.LENGTH_SHORT).show();
                    return;
                }

                RadioButton selectedRb = dialogView.findViewById(checkedId);
                String reason = selectedRb.getText().toString();
                
                // Map back to English reason if selected in Kannada for database storage
                String englishReason = reason;
                if (isKannada) {
                    if (checkedId == R.id.rbBusy) englishReason = "Busy with another task";
                    else if (checkedId == R.id.rbEmergency) englishReason = "Emergency";
                    else if (checkedId == R.id.rbVehicle) englishReason = "Vehicle Issue";
                    else if (checkedId == R.id.rbAssigned) englishReason = "Already Assigned";
                    else if (checkedId == R.id.rbOther) {
                        englishReason = etDeclineReasonOther.getText().toString().trim();
                        if (englishReason.isEmpty()) englishReason = "Other";
                    }
                }

                SharedPreferences prefs = getContext().getSharedPreferences("ParkVisionPrefs", Context.MODE_PRIVATE);
                final int assignmentId = prefs.getInt("current_assignment_id", -1);
                final String finalEnglishReason = englishReason;
                final String finalReason = reason;

                if (assignmentId == -1) {
                    Toast.makeText(getContext(), "Error: No active assignment ID found to decline", Toast.LENGTH_SHORT).show();
                    return;
                }

                InteractiveMapView.Hotspot active = mainActivity != null ? mainActivity.getActiveAssignment() : null;
                final String location = active != null ? active.name : "Unknown Hotspot";
                final int severity = active != null ? (int) (active.impactScore * 100) : 0;

                NetworkClient.getInstance().declineAssignment(assignmentId, finalEnglishReason, new NetworkClient.ApiCallback() {
                    @Override
                    public void onSuccess(String response) {
                        // Save to local history
                        addLocalHistoryItem(assignmentId, location, "declined", severity, finalEnglishReason);

                        if (mainActivity != null) {
                            mainActivity.setActiveAssignment(null);
                            mainActivity.setAssignmentAccepted(false);
                            mainActivity.setNavigating(false);
                        }
                        updateWorkflowState();

                        String toastText = isKannada ? "ನಿಯೋಜನೆ ನಿರಾಕರಿಸಲಾಗಿದೆ: " + finalReason : "Assignment Declined: " + finalReason;
                        if (mainActivity != null) {
                            Toast.makeText(mainActivity, toastText, Toast.LENGTH_LONG).show();
                        }
                        dialog.dismiss();
                        if (mainActivity != null) {
                            mainActivity.navigateToTab(R.id.navigation_home);
                        }
                    }

                    @Override
                    public void onFailure(String error) {
                        if (mainActivity != null) {
                            Toast.makeText(mainActivity, "Failed to decline mission: " + error, Toast.LENGTH_LONG).show();
                        }
                    }
                });
            }
        });

        dialog.show();
    }

    private void updateLanguageUI(View view) {
        if (getActivity() == null) return;
        SharedPreferences prefs = getActivity().getSharedPreferences("ParkVisionPrefs", Context.MODE_PRIVATE);
        boolean isKannada = "kn".equals(prefs.getString("app_language", "en"));

        // State 0 views
        TextView tvNoActiveTitle = view.findViewById(R.id.tvNoActiveTitle);
        TextView tvNoActiveDesc = view.findViewById(R.id.tvNoActiveDesc);
        TextView tvAssignmentsTitle = view.findViewById(R.id.tvAssignmentsTitle);

        // State 1 views
        TextView tvBriefingTitle = view.findViewById(R.id.tvBriefingTitle);
        TextView tvBriefingDistLabel = view.findViewById(R.id.tvBriefingDistLabel);
        TextView tvBriefingDistValue = view.findViewById(R.id.tvBriefingDistValue);
        TextView tvBriefingEtaLabel = view.findViewById(R.id.tvBriefingEtaLabel);
        TextView tvBriefingEtaValue = view.findViewById(R.id.tvBriefingEtaValue);
        TextView tvBriefingSeverityLabel = view.findViewById(R.id.tvBriefingSeverityLabel);
        TextView tvBriefingSeverityValue = view.findViewById(R.id.tvBriefingSeverityValue);
        TextView tvBriefingReportTitle = view.findViewById(R.id.tvBriefingReportTitle);
        Button btnDecline = view.findViewById(R.id.btnDecline);
        Button btnAccept = view.findViewById(R.id.btnAccept);

        // State 2 views
        TextView tvNavTitle = view.findViewById(R.id.tvNavTitle);
        TextView tvNavInProgressLabel = view.findViewById(R.id.tvNavInProgressLabel);
        TextView tvNavLiveTrackingLabel = view.findViewById(R.id.tvNavLiveTrackingLabel);
        TextView tvNavAwayLabel = view.findViewById(R.id.tvNavAwayLabel);
        Button btnReachedLocation = view.findViewById(R.id.btnReachedLocation);

        // State 3 views
        TextView tvCompleteTitle = view.findViewById(R.id.tvCompleteTitle);
        TextView tvCompleteDesc = view.findViewById(R.id.tvCompleteDesc);
        TextView tvCompleteResponseLabel = view.findViewById(R.id.tvCompleteResponseLabel);
        TextView tvCompleteResponseValue = view.findViewById(R.id.tvCompleteResponseValue);
        TextView tvCompleteOnSiteLabel = view.findViewById(R.id.tvCompleteOnSiteLabel);
        TextView tvCompleteOnSiteValue = view.findViewById(R.id.tvCompleteOnSiteValue);
        TextView tvCompleteTotalLabel = view.findViewById(R.id.tvCompleteTotalLabel);
        TextView tvCompleteTotalValue = view.findViewById(R.id.tvCompleteTotalValue);
        Button btnBackHome = view.findViewById(R.id.btnBackHome);

        if (isKannada) {
            if (tvAssignmentsTitle != null) tvAssignmentsTitle.setText("ನಿಯೋಜನೆಗಳು");
            if (tvNoActiveTitle != null) tvNoActiveTitle.setText("ಯಾವುದೇ ಸಕ್ರಿಯ ಹಾಟ್‌ಸ್ಪಾಟ್‌ಗಳನ್ನು ನಿಯೋಜಿಸಲಾಗಿಲ್ಲ");
            if (tvNoActiveDesc != null) tvNoActiveDesc.setText("ಎಐ ಸ್ವಯಂಚಾಲಿತ ರವಾನೆ ಹಂಚಿಕೆಗಳಿಗಾಗಿ ನಿರೀಕ್ಷಿಸಿ.");

            if (tvBriefingTitle != null) tvBriefingTitle.setText("ಸಕ್ರಿಯ ಮಿಷನ್");
            if (tvBriefingDistLabel != null) tvBriefingDistLabel.setText("ದೂರ");
            if (tvBriefingEtaLabel != null) tvBriefingEtaLabel.setText("ಅಂದಾಜು ಸಮಯ");
            if (tvBriefingSeverityLabel != null) tvBriefingSeverityLabel.setText("ತೀವ್ರತೆಯ ಸ್ಕೋರ್");
            if (tvBriefingSeverityValue != null) tvBriefingSeverityValue.setText("920");
            if (tvBriefingReportTitle != null) tvBriefingReportTitle.setText("ಮಿಷನ್ ಮಾಹಿತಿ");
            if (btnDecline != null) btnDecline.setText("ತಿರಸ್ಕರಿಸಿ");
            if (btnAccept != null) btnAccept.setText("ಮಿಷನ್ ಸ್ವೀಕರಿಸಿ");

            if (tvNavTitle != null) tvNavTitle.setText("ನಕ್ಷೆ ಮಾರ್ಗದರ್ಶನ");
            if (tvNavInProgressLabel != null) tvNavInProgressLabel.setText("ಮಿಷನ್ ಪ್ರಗತಿಯಲ್ಲಿದೆ");
            if (tvNavLiveTrackingLabel != null) tvNavLiveTrackingLabel.setText("ಲೈವ್ ಟ್ರ್ಯಾಕಿಂಗ್");
            if (btnReachedLocation != null) btnReachedLocation.setText("ಸ್ಥಳ ತಲುಪಿದೆ");

            if (tvCompleteTitle != null) tvCompleteTitle.setText("ಮಿಷನ್ ಪೂರ್ಣಗೊಂಡಿದೆ!");
            if (tvCompleteDesc != null) tvCompleteDesc.setText("ಅತ್ಯುತ್ತಮ ಕೆಲಸ, ಅಧಿಕಾರಿ. ನೀವು ಯಶಸ್ವಿಯಾಗಿ ಮಿಷನ್ ಪೂರ್ಣಗೊಳಿಸಿದ್ದೀರಿ.");
            if (tvCompleteResponseLabel != null) tvCompleteResponseLabel.setText("ಪ್ರತಿಕ್ರಿಯೆ ಸಮಯ");
            if (tvCompleteResponseValue != null) tvCompleteResponseValue.setText("4 ನಿಮಿಷ");
            if (tvCompleteOnSiteLabel != null) tvCompleteOnSiteLabel.setText("ಸ್ಥಳದಲ್ಲಿ ಕಳೆದ ಸಮಯ");
            if (tvCompleteOnSiteValue != null) tvCompleteOnSiteValue.setText("25 ನಿಮಿಷ");
            if (tvCompleteTotalLabel != null) tvCompleteTotalLabel.setText("ಒಟ್ಟು ಸಮಯ");
            if (tvCompleteTotalValue != null) tvCompleteTotalValue.setText("29 ನಿಮಿಷ");
            if (btnBackHome != null) btnBackHome.setText("ಮುಖಪುಟಕ್ಕೆ ಹಿಂತಿರುಗಿ");
        } else {
            if (tvAssignmentsTitle != null) tvAssignmentsTitle.setText("Assignments");
            if (tvNoActiveTitle != null) tvNoActiveTitle.setText("No Active Hotspots Assigned");
            if (tvNoActiveDesc != null) tvNoActiveDesc.setText("Standby for AI automated dispatcher allocations.");

            if (tvBriefingTitle != null) tvBriefingTitle.setText("Active Mission");
            if (tvBriefingDistLabel != null) tvBriefingDistLabel.setText("Distance");
            if (tvBriefingEtaLabel != null) tvBriefingEtaLabel.setText("ETA");
            if (tvBriefingSeverityLabel != null) tvBriefingSeverityLabel.setText("Severity Score");
            if (tvBriefingSeverityValue != null) tvBriefingSeverityValue.setText("920");
            if (tvBriefingReportTitle != null) tvBriefingReportTitle.setText("Mission Briefing");
            if (btnDecline != null) btnDecline.setText("DECLINE");
            if (btnAccept != null) btnAccept.setText("ACCEPT MISSION");

            if (tvNavTitle != null) tvNavTitle.setText("Navigation");
            if (tvNavInProgressLabel != null) tvNavInProgressLabel.setText("Mission In Progress");
            if (tvNavLiveTrackingLabel != null) tvNavLiveTrackingLabel.setText("Live Tracking");
            if (btnReachedLocation != null) btnReachedLocation.setText("Reached Location");

            if (tvCompleteTitle != null) tvCompleteTitle.setText("Mission Completed!");
            if (tvCompleteDesc != null) tvCompleteDesc.setText("Great work, Officer. You have successfully completed the mission.");
            if (tvCompleteResponseLabel != null) tvCompleteResponseLabel.setText("Response Time");
            if (tvCompleteResponseValue != null) tvCompleteResponseValue.setText("4 Min");
            if (tvCompleteOnSiteLabel != null) tvCompleteOnSiteLabel.setText("On-Site Time");
            if (tvCompleteOnSiteValue != null) tvCompleteOnSiteValue.setText("25 Min");
            if (tvCompleteTotalLabel != null) tvCompleteTotalLabel.setText("Total Time");
            if (tvCompleteTotalValue != null) tvCompleteTotalValue.setText("29 Min");
            if (btnBackHome != null) btnBackHome.setText("Back to Home");
        }

        com.google.android.material.tabs.TabLayout tabLayout = view.findViewById(R.id.tabLayoutAssignments);
        if (tabLayout != null) {
            com.google.android.material.tabs.TabLayout.Tab tab0 = tabLayout.getTabAt(0);
            com.google.android.material.tabs.TabLayout.Tab tab1 = tabLayout.getTabAt(1);
            if (tab0 != null) {
                tab0.setText(isKannada ? "ಸಕ್ರಿಯ ಮಿಷನ್" : "Active Mission");
            }
            if (tab1 != null) {
                tab1.setText(isKannada ? "ಇತಿಹಾಸ" : "History Log");
            }
        }

        TextView tvHistoryHeaderTitle = view.findViewById(R.id.tvHistoryHeaderTitle);
        if (tvHistoryHeaderTitle != null) {
            tvHistoryHeaderTitle.setText(isKannada ? "ಮಿಷನ್ ದಾಖಲೆಗಳ ಇತಿಹಾಸ" : "Missions Logs History");
        }
    }

    private void renderHistoryItems(org.json.JSONArray arr, boolean isKannada) {
        if (getContext() == null || layoutHistoryItems == null) return;
        layoutHistoryItems.removeAllViews();
        
        try {
            for (int i = 0; i < arr.length(); i++) {
                org.json.JSONObject obj = arr.getJSONObject(i);
                int id = obj.optInt("id", 0);
                String status = obj.optString("status", "");
                String reason = obj.optString("decline_reason", "");
                
                String location = "Unknown Hotspot";
                int severity = 0;
                if (obj.has("hotspot")) {
                    org.json.JSONObject hotspotObj = obj.getJSONObject("hotspot");
                    location = hotspotObj.optString("location", "Unknown Hotspot");
                    double impact = hotspotObj.optDouble("severity_score", 0.0);
                    severity = (int) (impact <= 10.0 ? impact * 100 : impact);
                } else {
                    location = obj.optString("location", "Unknown Hotspot");
                    severity = obj.optInt("severity_score", 0);
                }
                
                String timestamp = obj.optString("timestamp", "");
                if (timestamp.isEmpty()) {
                    String timeStr = obj.optString("completed_at", "");
                    if (timeStr.isEmpty()) {
                        timeStr = obj.optString("created_at", "");
                    }
                    if (!timeStr.isEmpty()) {
                        try {
                            java.text.SimpleDateFormat isoFormat = new java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", java.util.Locale.US);
                            java.util.Date parsedDate = isoFormat.parse(timeStr);
                            java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("dd MMM yyyy, hh:mm a", java.util.Locale.US);
                            timestamp = (status.equalsIgnoreCase("completed") ? "Completed: " : "Declined: ") + sdf.format(parsedDate);
                        } catch (Exception ex) {
                            timestamp = timeStr;
                        }
                    }
                }
                
                View item = LayoutInflater.from(getContext()).inflate(R.layout.item_assignment_history, layoutHistoryItems, false);
                
                TextView tvHistoryMissionNum = item.findViewById(R.id.tvHistoryMissionNum);
                TextView tvHistoryStatusBadge = item.findViewById(R.id.tvHistoryStatusBadge);
                TextView tvHistoryLocation = item.findViewById(R.id.tvHistoryLocation);
                TextView tvHistoryDetails = item.findViewById(R.id.tvHistoryDetails);
                
                if (tvHistoryMissionNum != null) {
                    tvHistoryMissionNum.setText((isKannada ? "ಮಿಷನ್ #" : "Mission #") + id);
                }
                
                if (tvHistoryLocation != null) {
                    tvHistoryLocation.setText(TranslationUtils.translate(location, isKannada));
                }
                
                if (tvHistoryStatusBadge != null) {
                    if ("completed".equalsIgnoreCase(status)) {
                        tvHistoryStatusBadge.setText(isKannada ? "ಪೂರ್ಣಗೊಂಡಿದೆ" : "COMPLETED");
                        tvHistoryStatusBadge.setTextColor(Color.parseColor("#10B981"));
                        tvHistoryStatusBadge.setBackgroundResource(R.drawable.bg_status_badge_green);
                    } else {
                        tvHistoryStatusBadge.setText(isKannada ? "ತಿರಸ್ಕರಿಸಲಾಗಿದೆ" : "DECLINED");
                        tvHistoryStatusBadge.setTextColor(Color.parseColor("#EF4444"));
                        tvHistoryStatusBadge.setBackgroundResource(R.drawable.bg_status_badge_red);
                    }
                }
                
                if (tvHistoryDetails != null) {
                    StringBuilder details = new StringBuilder();
                    if (!timestamp.isEmpty()) {
                        details.append(TranslationUtils.translate(timestamp, isKannada));
                    }
                    if ("declined".equalsIgnoreCase(status) && !reason.isEmpty()) {
                        if (details.length() > 0) details.append("\n");
                        details.append(isKannada ? "ಕಾರಣ: " : "Reason: ").append(TranslationUtils.translate(reason, isKannada));
                    }
                    if (severity > 0) {
                        if (details.length() > 0) details.append(" | ");
                        details.append(isKannada ? "ತೀವ್ರತೆ: " : "Severity: ").append(severity);
                    }
                    tvHistoryDetails.setText(details.toString());
                }
                
                layoutHistoryItems.addView(item);
            }
        } catch (Exception e) {
            Log.e("AssignmentsFragment", "Error rendering history items: " + e.getMessage());
        }
    }

    private void showLocalHistoryList(SharedPreferences prefs, boolean isKannada) {
        seedLocalHistoryIfEmpty(prefs);
        try {
            String historyStr = prefs.getString("assignment_history_local", "[]");
            org.json.JSONArray arr = new org.json.JSONArray(historyStr);
            renderHistoryItems(arr, isKannada);
        } catch (Exception e) {
            Log.e("AssignmentsFragment", "Error reading local history: " + e.getMessage());
        }
    }

    private void seedLocalHistoryIfEmpty(SharedPreferences prefs) {
        if (!prefs.contains("assignment_history_local")) {
            try {
                org.json.JSONArray arr = new org.json.JSONArray();
                
                org.json.JSONObject item1 = new org.json.JSONObject();
                item1.put("id", 101);
                item1.put("location", "MG Road Junction");
                item1.put("status", "completed");
                item1.put("severity_score", 720);
                item1.put("timestamp", "Completed: 23 Jun 2026, 02:30 PM");
                arr.put(item1);

                org.json.JSONObject item2 = new org.json.JSONObject();
                item2.put("id", 98);
                item2.put("location", "Brigade Road Crossing");
                item2.put("status", "completed");
                item2.put("severity_score", 810);
                item2.put("timestamp", "Completed: 23 Jun 2026, 01:15 PM");
                arr.put(item2);

                org.json.JSONObject item3 = new org.json.JSONObject();
                item3.put("id", 92);
                item3.put("location", "Indiranagar 100ft Road");
                item3.put("status", "declined");
                item3.put("severity_score", 640);
                item3.put("decline_reason", "Already Assigned");
                item3.put("timestamp", "Declined: 23 Jun 2026, 11:00 AM");
                arr.put(item3);

                prefs.edit().putString("assignment_history_local", arr.toString()).apply();
            } catch (Exception e) {
                Log.e("AssignmentsFragment", "Error seeding mock history: " + e.getMessage());
            }
        }
    }

    private void addLocalHistoryItem(int id, String location, String status, int severity, String reason) {
        Context context = getContext();
        if (context == null) {
            context = mainActivity;
        }
        if (context == null) return;
        SharedPreferences prefs = context.getSharedPreferences("ParkVisionPrefs", Context.MODE_PRIVATE);
        seedLocalHistoryIfEmpty(prefs);
        try {
            String historyStr = prefs.getString("assignment_history_local", "[]");
            org.json.JSONArray arr = new org.json.JSONArray(historyStr);
            
            org.json.JSONObject newItem = new org.json.JSONObject();
            newItem.put("id", id);
            newItem.put("location", location);
            newItem.put("status", status);
            newItem.put("severity_score", severity);
            if (reason != null && !reason.isEmpty()) {
                newItem.put("decline_reason", reason);
            }
            
            java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("dd MMM yyyy, hh:mm a", java.util.Locale.US);
            String formattedDate = sdf.format(new java.util.Date());
            newItem.put("timestamp", (status.equalsIgnoreCase("completed") ? "Completed: " : "Declined: ") + formattedDate);

            org.json.JSONArray newArr = new org.json.JSONArray();
            newArr.put(newItem);
            for (int i = 0; i < arr.length(); i++) {
                newArr.put(arr.get(i));
            }

            prefs.edit().putString("assignment_history_local", newArr.toString()).apply();
        } catch (Exception e) {
            Log.e("AssignmentsFragment", "Error adding local history: " + e.getMessage());
        }
    }

    private void loadAssignmentsHistory() {
        if (getContext() == null || getActivity() == null || layoutHistoryItems == null) return;
        
        layoutHistoryItems.removeAllViews();
        
        SharedPreferences prefs = getActivity().getSharedPreferences("ParkVisionPrefs", Context.MODE_PRIVATE);
        final int officerId = prefs.getInt("current_officer_id", -1);
        final boolean isKannada = "kn".equals(prefs.getString("app_language", "en"));
        
        if (officerId == -1) {
            showLocalHistoryList(prefs, isKannada);
            return;
        }

        if (mainActivity != null) {
            mainActivity.showServerLoading("Fetching Assignments History...");
        }

        NetworkClient.getInstance().getAssignmentsHistory(officerId, new NetworkClient.ApiCallback() {
            @Override
            public void onSuccess(String response) {
                if (mainActivity != null) {
                    mainActivity.hideServerLoading();
                }
                try {
                    org.json.JSONArray arr = new org.json.JSONArray(response);
                    if (arr.length() == 0) {
                        showLocalHistoryList(prefs, isKannada);
                    } else {
                        renderHistoryItems(arr, isKannada);
                    }
                } catch (Exception e) {
                    Log.e("AssignmentsFragment", "Error parsing history: " + e.getMessage());
                    showLocalHistoryList(prefs, isKannada);
                }
            }

            @Override
            public void onFailure(String error) {
                if (mainActivity != null) {
                    mainActivity.hideServerLoading();
                }
                Log.e("AssignmentsFragment", "Failed to fetch history from server: " + error);
                showLocalHistoryList(prefs, isKannada);
            }
        });
    }

    private double calculateDistance(double lat1, double lon1, double lat2, double lon2) {
        double theta = lon1 - lon2;
        double dist = Math.sin(Math.toRadians(lat1)) * Math.sin(Math.toRadians(lat2))
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) * Math.cos(Math.toRadians(theta));
        dist = Math.acos(dist);
        dist = Math.toDegrees(dist);
        dist = dist * 60 * 1.1515 * 1.609344; // convert to kilometers
        if (Double.isNaN(dist)) return 0.4;
        return dist;
    }
}
