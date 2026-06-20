package com.example.parkvision;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.navigation.NavigationBarView;

public class MainActivity extends AppCompatActivity {

    // App state
    private boolean onDuty = true;
    private boolean assignmentAccepted = false;
    private boolean navigating = false;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        dbHelper = new DatabaseHelper(this);

        BottomNavigationView navView = findViewById(R.id.nav_view);
        
        // Apply language preferences to menu items
        SharedPreferences prefs = getSharedPreferences("ParkVisionPrefs", Context.MODE_PRIVATE);
        boolean isKannada = "kn".equals(prefs.getString("app_language", "en"));
        if (isKannada) {
            navView.getMenu().findItem(R.id.navigation_home).setTitle("ಮುಖಪುಟ");
            navView.getMenu().findItem(R.id.navigation_assignments).setTitle("ನಿಯೋಜನೆಗಳು");
            navView.getMenu().findItem(R.id.navigation_map).setTitle("ನಕ್ಷೆ");
            navView.getMenu().findItem(R.id.navigation_performance).setTitle("ಕಾರ್ಯಕ್ಷಮತೆ");
            navView.getMenu().findItem(R.id.navigation_profile).setTitle("ಪ್ರೊಫೈಲ್");
        }

        navView.setOnItemSelectedListener(new NavigationBarView.OnItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                Fragment selectedFragment = null;
                int id = item.getItemId();

                if (id == R.id.navigation_home) {
                    selectedFragment = new HomeFragment();
                } else if (id == R.id.navigation_assignments) {
                    selectedFragment = new AssignmentsFragment();
                } else if (id == R.id.navigation_map) {
                    selectedFragment = new MapFragment();
                } else if (id == R.id.navigation_performance) {
                    selectedFragment = new PerformanceFragment();
                } else if (id == R.id.navigation_profile) {
                    selectedFragment = new ProfileFragment();
                }

                if (selectedFragment != null) {
                    getSupportFragmentManager().beginTransaction()
                            .replace(R.id.fragment_container, selectedFragment)
                            .commit();
                    return true;
                }
                return false;
            }
        });

        // Load default fragment (Home)
        if (savedInstanceState == null) {
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.fragment_container, new HomeFragment())
                    .commit();
        }
    }

    public boolean isOnDuty() {
        return onDuty;
    }

    public void setOnDuty(boolean onDuty) {
        this.onDuty = onDuty;
        String status = onDuty ? "Active Duty" : "Off Duty";
        Toast.makeText(this, "Status Changed: " + status, Toast.LENGTH_SHORT).show();
    }

    public DatabaseHelper getDbHelper() {
        return dbHelper;
    }

    public InteractiveMapView.Hotspot getActiveAssignment() {
        return dbHelper.getActiveAssignment();
    }

    public void setActiveAssignment(InteractiveMapView.Hotspot assignment) {
        if (assignment == null) {
            InteractiveMapView.Hotspot current = dbHelper.getActiveAssignment();
            if (current != null) {
                dbHelper.updateHotspotStatus(current.name, "ACTIVE");
            }
        } else {
            dbHelper.updateHotspotStatus(assignment.name, "ASSIGNED");
        }
    }

    public boolean isAssignmentAccepted() {
        return assignmentAccepted;
    }

    public void setAssignmentAccepted(boolean accepted) {
        this.assignmentAccepted = accepted;
        if (!accepted) {
            this.navigating = false;
        }
    }

    public boolean isNavigating() {
        return navigating;
    }

    public void setNavigating(boolean navigating) {
        this.navigating = navigating;
    }

    public void navigateToTab(int menuId) {
        BottomNavigationView navView = findViewById(R.id.nav_view);
        navView.setSelectedItemId(menuId);
    }
}