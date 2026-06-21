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

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.cardview.widget.CardView;
import androidx.fragment.app.Fragment;

public class AssignmentsFragment extends Fragment {

    private MainActivity mainActivity;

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
                            Toast.makeText(getContext(), "Failed to accept assignment: " + error, Toast.LENGTH_LONG).show();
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
                        // fallback local resolve
                        InteractiveMapView.Hotspot active = mainActivity.getActiveAssignment();
                        if (active != null) {
                            mainActivity.getDbHelper().incrementViolationsResolved(active.name);
                        }
                        mainActivity.setActiveAssignment(null);
                        mainActivity.setAssignmentAccepted(false);
                        mainActivity.setNavigating(false);
                        mainActivity.navigateToTab(R.id.navigation_home);
                        return;
                    }

                    btnBackHome.setEnabled(false);
                    NetworkClient.getInstance().completeAssignment(assignmentId, new NetworkClient.ApiCallback() {
                        @Override
                        public void onSuccess(String response) {
                            if (btnBackHome != null) btnBackHome.setEnabled(true);
                            InteractiveMapView.Hotspot active = mainActivity.getActiveAssignment();
                            if (active != null) {
                                mainActivity.getDbHelper().incrementViolationsResolved(active.name);
                            }
                            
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
                            Toast.makeText(getContext(), "Failed to complete assignment: " + error, Toast.LENGTH_LONG).show();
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
            if (mainActivity.isNavigating()) {
                if (layoutNavigation != null) layoutNavigation.setVisibility(View.VISIBLE);
                if (tvNavLocationName != null) {
                    tvNavLocationName.setText(TranslationUtils.translate(active.name, isKannada));
                }
                
                if (tvNavStats != null) {
                    tvNavStats.setText(isKannada ? "ಅಂದಾಜು ಸಮಯ: 3 ನಿಮಿಷ | ದೂರ: 1.2 ಕಿಮೀ" : "ETA: 3 min | Distance: 1.2 km");
                }
                TextView tvNavAwayLabel = rootView.findViewById(R.id.tvNavAwayLabel);
                if (tvNavAwayLabel != null) {
                    tvNavAwayLabel.setText(isKannada ? "ನೀವು 1.2 ಕಿಮೀ ದೂರದಲ್ಲಿದ್ದೀರಿ" : "You are 1.2 km away");
                }

                // Feed details to navigation mini map
                if (mapViewNav != null) {
                    mapViewNav.setHotspots(mainActivity.getDbHelper().getActiveHotspots());
                    mapViewNav.setNavigationDestination(active);
                }
            } else {
                if (layoutBriefing != null) layoutBriefing.setVisibility(View.VISIBLE);
                if (tvBriefingLocationName != null) {
                    tvBriefingLocationName.setText(TranslationUtils.translate(active.name, isKannada));
                }
                
                String typeTrans = TranslationUtils.translate(active.violationType, isKannada);
                String classLabel = isKannada ? "ವರ್ಗ: " : "Class: ";
                String classTrans = TranslationUtils.translate(active.vehicleType, isKannada);
                if (tvBriefingReport != null) {
                    tvBriefingReport.setText("• " + typeTrans + "\n• " + classLabel + classTrans);
                }
                
                int score = (int) (active.impactScore * 100);
                if (score == 980) score = 920; // KR Market alignment
                if (tvBriefingMissionNum != null) {
                    tvBriefingMissionNum.setText((isKannada ? "ಮಿಷನ್ #105 (ತೀವ್ರತೆ: " : "Mission #105 (Severity: ") + score + ")");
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

                if (assignmentId != -1) {
                    NetworkClient.getInstance().declineAssignment(assignmentId, finalEnglishReason, new NetworkClient.ApiCallback() {
                        @Override
                        public void onSuccess(String response) {
                            InteractiveMapView.Hotspot current = mainActivity.getActiveAssignment();
                            if (current != null) {
                                mainActivity.getDbHelper().recordDecline(current.name, finalEnglishReason);
                            }
                            mainActivity.setActiveAssignment(null);
                            mainActivity.setAssignmentAccepted(false);
                            mainActivity.setNavigating(false);
                            updateWorkflowState();

                            String toastText = isKannada ? "ನಿಯೋಜನೆ ನಿರಾಕರಿಸಲಾಗಿದೆ: " + finalReason : "Assignment Declined: " + finalReason;
                            Toast.makeText(getContext(), toastText, Toast.LENGTH_LONG).show();
                            dialog.dismiss();
                            mainActivity.navigateToTab(R.id.navigation_home);
                        }

                        @Override
                        public void onFailure(String error) {
                            Toast.makeText(getContext(), "Failed to decline assignment: " + error, Toast.LENGTH_LONG).show();
                        }
                    });
                } else {
                    InteractiveMapView.Hotspot current = mainActivity.getActiveAssignment();
                    if (current != null) {
                        mainActivity.getDbHelper().recordDecline(current.name, englishReason);
                    }
                    mainActivity.setActiveAssignment(null);
                    mainActivity.setAssignmentAccepted(false);
                    mainActivity.setNavigating(false);
                    updateWorkflowState();

                    String toastText = isKannada ? "ನಿಯೋಜನೆ ನಿರಾಕರಿಸಲಾಗಿದೆ: " + reason : "Assignment Declined: " + reason;
                    Toast.makeText(getContext(), toastText, Toast.LENGTH_LONG).show();
                    dialog.dismiss();
                    mainActivity.navigateToTab(R.id.navigation_home);
                }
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
            if (tvNoActiveTitle != null) tvNoActiveTitle.setText("ಯಾವುದೇ ಸಕ್ರಿಯ ಹಾಟ್‌ಸ್ಪಾಟ್‌ಗಳನ್ನು ನಿಯೋಜಿಸಲಾಗಿಲ್ಲ");
            if (tvNoActiveDesc != null) tvNoActiveDesc.setText("ಎಐ ಸ್ವಯಂಚಾಲಿತ ರವಾನೆ ಹಂಚಿಕೆಗಳಿಗಾಗಿ ನಿರೀಕ್ಷಿಸಿ.");

            if (tvBriefingTitle != null) tvBriefingTitle.setText("ಸಕ್ರಿಯ ಮಿಷನ್");
            if (tvBriefingDistLabel != null) tvBriefingDistLabel.setText("ದೂರ");
            if (tvBriefingDistValue != null) tvBriefingDistValue.setText("1.2 ಕಿಮೀ");
            if (tvBriefingEtaLabel != null) tvBriefingEtaLabel.setText("ಅಂದಾಜು ಸಮಯ");
            if (tvBriefingEtaValue != null) tvBriefingEtaValue.setText("4 ನಿಮಿಷ");
            if (tvBriefingSeverityLabel != null) tvBriefingSeverityLabel.setText("ತೀವ್ರತೆಯ ಸ್ಕೋರ್");
            if (tvBriefingSeverityValue != null) tvBriefingSeverityValue.setText("920");
            if (tvBriefingReportTitle != null) tvBriefingReportTitle.setText("ಮಿಷನ್ ಮಾಹಿತಿ");
            if (btnDecline != null) btnDecline.setText("ತಿರಸ್ಕರಿಸಿ");
            if (btnAccept != null) btnAccept.setText("ಮಿಷನ್ ಸ್ವೀಕರಿಸಿ");

            if (tvNavTitle != null) tvNavTitle.setText("ನಕ್ಷೆ ಮಾರ್ಗದರ್ಶನ");
            if (tvNavInProgressLabel != null) tvNavInProgressLabel.setText("ಮಿಷನ್ ಪ್ರಗತಿಯಲ್ಲಿದೆ");
            if (tvNavLiveTrackingLabel != null) tvNavLiveTrackingLabel.setText("ಲೈವ್ ಟ್ರ್ಯಾಕಿಂಗ್");
            if (tvNavAwayLabel != null) tvNavAwayLabel.setText("ನೀವು 1.2 ಕಿಮೀ ದೂರದಲ್ಲಿದ್ದೀರಿ");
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
            if (tvNoActiveTitle != null) tvNoActiveTitle.setText("No Active Hotspots Assigned");
            if (tvNoActiveDesc != null) tvNoActiveDesc.setText("Standby for AI automated dispatcher allocations.");

            if (tvBriefingTitle != null) tvBriefingTitle.setText("Active Mission");
            if (tvBriefingDistLabel != null) tvBriefingDistLabel.setText("Distance");
            if (tvBriefingDistValue != null) tvBriefingDistValue.setText("1.2 km");
            if (tvBriefingEtaLabel != null) tvBriefingEtaLabel.setText("ETA");
            if (tvBriefingEtaValue != null) tvBriefingEtaValue.setText("4 min");
            if (tvBriefingSeverityLabel != null) tvBriefingSeverityLabel.setText("Severity Score");
            if (tvBriefingSeverityValue != null) tvBriefingSeverityValue.setText("920");
            if (tvBriefingReportTitle != null) tvBriefingReportTitle.setText("Mission Briefing");
            if (btnDecline != null) btnDecline.setText("DECLINE");
            if (btnAccept != null) btnAccept.setText("ACCEPT MISSION");

            if (tvNavTitle != null) tvNavTitle.setText("Navigation");
            if (tvNavInProgressLabel != null) tvNavInProgressLabel.setText("Mission In Progress");
            if (tvNavLiveTrackingLabel != null) tvNavLiveTrackingLabel.setText("Live Tracking");
            if (tvNavAwayLabel != null) tvNavAwayLabel.setText("You are 1.2 km away");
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
    }
}
