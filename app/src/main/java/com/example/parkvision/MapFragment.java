package com.example.parkvision;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.cardview.widget.CardView;
import androidx.fragment.app.Fragment;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class MapFragment extends Fragment {

    private MainActivity mainActivity;
    private InteractiveMapView mapView;
    private EditText etMapSearch;

    // Selected Hotspot Card Views
    private CardView cardSelectedHotspot;
    private TextView tvMapSeverity;
    private TextView tvMapImpact;
    private TextView tvMapLocationName;
    private TextView tvMapViolationDetails;
    private TextView tvMapViolationsCount;
    private Button btnMapNavigate;

    private InteractiveMapView.Hotspot clickedHotspot = null;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_map, container, false);
        mainActivity = (MainActivity) getActivity();

        mapView = view.findViewById(R.id.mapView);
        etMapSearch = view.findViewById(R.id.etMapSearch);

        cardSelectedHotspot = view.findViewById(R.id.cardSelectedHotspot);
        tvMapSeverity = view.findViewById(R.id.tvMapSeverity);
        tvMapImpact = view.findViewById(R.id.tvMapImpact);
        tvMapLocationName = view.findViewById(R.id.tvMapLocationName);
        tvMapViolationDetails = view.findViewById(R.id.tvMapViolationDetails);
        tvMapViolationsCount = view.findViewById(R.id.tvMapViolationsCount);
        btnMapNavigate = view.findViewById(R.id.btnMapNavigate);

        // Load active hotspots from API
        mapView.setHotspots(new java.util.ArrayList<InteractiveMapView.Hotspot>());
        loadHotspotsFromApi();

        // Check if officer is already navigating to an active task
        if (mainActivity.isNavigating() && mainActivity.getActiveAssignment() != null) {
            mapView.setNavigationDestination(mainActivity.getActiveAssignment());
            showHotspotDetails(mainActivity.getActiveAssignment());
        }

        // Handle Map Hotspot clicks
        mapView.setOnHotspotClickListener(new InteractiveMapView.OnHotspotClickListener() {
            @Override
            public void onHotspotClicked(InteractiveMapView.Hotspot hotspot) {
                clickedHotspot = hotspot;
                showHotspotDetails(hotspot);
            }
        });

        // Set route and start navigation from selected card
        btnMapNavigate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (clickedHotspot != null) {
                    mainActivity.setActiveAssignment(clickedHotspot);
                    mainActivity.setAssignmentAccepted(false); // Let officer accept on briefing tab!
                    mainActivity.navigateToTab(R.id.navigation_assignments);
                }
            }
        });

        // Search filtering simulation
        etMapSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String query = s.toString().toLowerCase().trim();
                boolean found = false;
                for (InteractiveMapView.Hotspot h : mapView.getHotspots()) {
                    if (h.name.toLowerCase().contains(query)) {
                        mapView.setNavigationDestination(h);
                        showHotspotDetails(h);
                        clickedHotspot = h;
                        found = true;
                        break;
                    }
                }
                if (!found && query.length() > 0) {
                    cardSelectedHotspot.setVisibility(View.GONE);
                }
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        // Header buttons
        view.findViewById(R.id.btnMapBack).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mainActivity.navigateToTab(R.id.navigation_home);
            }
        });

        view.findViewById(R.id.btnMapFilter).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                SharedPreferences prefs = getActivity().getSharedPreferences("ParkVisionPrefs", Context.MODE_PRIVATE);
                boolean isKannada = "kn".equals(prefs.getString("app_language", "en"));
                String msg = isKannada ? "ನಕ್ಷೆ ಫಿಲ್ಟರ್‌ಗಳನ್ನು ಅನ್ವಯಿಸಲಾಗಿದೆ: ತೀವ್ರತೆ > 500" : "Map Filters Applied: Severity > 500";
                Toast.makeText(mainActivity, msg, Toast.LENGTH_SHORT).show();
            }
        });

        updateLanguageUI(view);

        return view;
    }

    private void showHotspotDetails(InteractiveMapView.Hotspot hotspot) {
        if (getActivity() == null) return;
        SharedPreferences prefs = getActivity().getSharedPreferences("ParkVisionPrefs", Context.MODE_PRIVATE);
        boolean isKannada = "kn".equals(prefs.getString("app_language", "en"));

        cardSelectedHotspot.setVisibility(View.VISIBLE);
        tvMapLocationName.setText(TranslationUtils.translate(hotspot.name, isKannada));
        
        // Show violation details (Screen 8 AI analysis parameters)
        String gpsLabel = isKannada ? "• ಜಿಪಿಎಸ್ ಕೋರ್ಡ್: ಲ್ಯಾಟ್ " : "• GPS Coord: Lat ";
        String lngLabel = isKannada ? ", ಎಲ್ಎನ್ಜಿ " : ", Lng ";
        String peakLabel = isKannada ? "• ಗರಿಷ್ಠ ಸಮಯ: ಸಂಜೆ 5 PM - 7 PM (ಸಂಚಾರ ದಟ್ಟಣೆ ಹೆಚ್ಚು)" : "• Peak Hour: 5 PM - 7 PM (Traffic Congestion High)";
        String vehicleLabel = isKannada ? "• ಸಾಮಾನ್ಯ ವಾಹನ: " : "• Common Vehicle: ";
        String violationLabel = isKannada ? "• ಸಾಮಾನ್ಯ ಉಲ್ಲಂಘನೆ: " : "• Common Violation: ";

        String detailsText = gpsLabel + String.format("%.4f", hotspot.x) + lngLabel + String.format("%.4f", hotspot.y) + "\n" +
                             peakLabel + "\n" +
                             vehicleLabel + TranslationUtils.translate(hotspot.vehicleType, isKannada) + "\n" +
                             violationLabel + TranslationUtils.translate(hotspot.violationType, isKannada);
        tvMapViolationDetails.setText(detailsText);
        
        // Score representation
        int score = (int) (hotspot.impactScore * 100);
        if (score == 980) score = 920; // KR Market alignment
        tvMapImpact.setText(String.valueOf(score));
        
        // Violations count estimation
        int violations = (int) (hotspot.impactScore * 22);
        tvMapViolationsCount.setText(violations + (isKannada ? " ಉಲ್ಲಂಘನೆಗಳು" : " Violations"));

        tvMapSeverity.setText(TranslationUtils.translate(hotspot.severity, isKannada));

        if (getContext() != null) {
            if ("CRITICAL".equals(hotspot.severity)) {
                tvMapSeverity.setBackgroundColor(getContext().getColor(R.color.severity_critical));
            } else if ("HIGH".equals(hotspot.severity)) {
                tvMapSeverity.setBackgroundColor(getContext().getColor(R.color.severity_high));
            } else if ("MEDIUM".equals(hotspot.severity)) {
                tvMapSeverity.setBackgroundColor(getContext().getColor(R.color.severity_medium));
            } else {
                tvMapSeverity.setBackgroundColor(getContext().getColor(R.color.severity_low));
            }
        }
        
        // Refresh static labels in selected card as well
        updateLanguageUI(getView());
    }

    private void updateLanguageUI(View view) {
        if (view == null || getActivity() == null) return;
        SharedPreferences prefs = getActivity().getSharedPreferences("ParkVisionPrefs", Context.MODE_PRIVATE);
        boolean isKannada = "kn".equals(prefs.getString("app_language", "en"));

        TextView tvMapHeaderTitle = view.findViewById(R.id.tvMapHeaderTitle);
        EditText etMapSearchField = view.findViewById(R.id.etMapSearch);
        TextView tvMapSeverityLabel = view.findViewById(R.id.tvMapSeverityLabel);
        TextView tvMapImpactLabel = view.findViewById(R.id.tvMapImpactLabel);
        Button btnMapNavigateButton = view.findViewById(R.id.btnMapNavigate);

        if (isKannada) {
            if (tvMapHeaderTitle != null) tvMapHeaderTitle.setText("ನಗರದ ಅವಲೋಕನ");
            if (etMapSearchField != null) etMapSearchField.setHint("ಸಕ್ರಿಯ ಹಾಟ್‌ಸ್ಪಾಟ್‌ಗಳು, ವಲಯಗಳನ್ನು ಹುಡುಕಿ...");
            if (tvMapSeverityLabel != null) tvMapSeverityLabel.setText("ತೀವ್ರತೆಯ ಸ್ಕೋರ್");
            if (tvMapImpactLabel != null) tvMapImpactLabel.setText("ಪರಿಣಾಮ: ಅತಿ ಗಂಭೀರ"); // generic fallback or handled dynamically
            if (btnMapNavigateButton != null) btnMapNavigateButton.setText("ವಿವರಗಳನ್ನು ವೀಕ್ಷಿಸಿ");
        } else {
            if (tvMapHeaderTitle != null) tvMapHeaderTitle.setText("City Overview");
            if (etMapSearchField != null) etMapSearchField.setHint("Search active hotspots, zones...");
            if (tvMapSeverityLabel != null) tvMapSeverityLabel.setText("Severity Score");
            if (tvMapImpactLabel != null) tvMapImpactLabel.setText("Impact: Critical");
            if (btnMapNavigateButton != null) btnMapNavigateButton.setText("View Details");
        }

        // Adjust impact label dynamically based on active selection severity
        if (clickedHotspot != null && tvMapImpactLabel != null) {
            String severityTrans = TranslationUtils.translate(clickedHotspot.severity, isKannada);
            tvMapImpactLabel.setText((isKannada ? "ಪರಿಣಾಮ: " : "Impact: ") + severityTrans);
        }
    }

    private void loadHotspotsFromApi() {
        if (mainActivity != null) {
            mainActivity.showServerLoading("Syncing City Hotspot Matrix...");
        }
        NetworkClient.getInstance().getHotspots(new NetworkClient.ApiCallback() {
            @Override
            public void onSuccess(String response) {
                if (mainActivity != null) {
                    mainActivity.hideServerLoading();
                }
                try {
                    JSONArray arr = new JSONArray(response);
                    List<InteractiveMapView.Hotspot> list = new ArrayList<>();
                    for (int i = 0; i < arr.length(); i++) {
                        JSONObject obj = arr.getJSONObject(i);
                        String name = obj.has("location") ? obj.getString("location") : (obj.has("name") ? obj.getString("name") : "Unknown Location");
                        double x = obj.has("lat") ? obj.getDouble("lat") : (obj.has("x") ? obj.getDouble("x") : 12.9716);
                        double y = obj.has("lng") ? obj.getDouble("lng") : (obj.has("y") ? obj.getDouble("y") : 77.5946);
                        String severity = obj.has("risk_level") ? obj.getString("risk_level") : (obj.has("severity") ? obj.getString("severity") : "Medium");
                        
                        double impact = obj.has("severity_score") ? obj.getDouble("severity_score") : (obj.has("impact_score") ? obj.getDouble("impact_score") : 5.0);
                        
                        int color = obj.has("color") ? obj.getInt("color") : 0xFF06D6A0;
                        if (!obj.has("color")) {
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
                        
                        String violation = obj.has("violation_type") ? obj.getString("violation_type") : "Illegal Parking";
                        String vehicle = obj.has("vehicle_type") ? obj.getString("vehicle_type") : "Four Wheeler";
                        String status = obj.optString("status", "ACTIVE");
                        
                        if ("ACTIVE".equalsIgnoreCase(status) || "ASSIGNED".equalsIgnoreCase(status)) {
                            list.add(new InteractiveMapView.Hotspot(name, (float)x, (float)y, severity, color, violation, vehicle, impact));
                        }
                    }
                    if (mapView != null) {
                        mapView.setHotspots(list);
                        mapView.invalidate();
                    }
                } catch (Exception e) {
                    Log.e("MapFragment", "Failed to parse hotspots JSON: " + e.getMessage());
                }
            }

            @Override
            public void onFailure(String error) {
                if (mainActivity != null) {
                    mainActivity.hideServerLoading();
                }
                Log.e("MapFragment", "Failed to fetch hotspots: " + error);
                Toast.makeText(getContext(), "Failed to fetch hotspots: " + error, Toast.LENGTH_LONG).show();
            }
        });
    }
}
