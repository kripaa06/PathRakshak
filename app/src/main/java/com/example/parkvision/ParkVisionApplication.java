package com.example.parkvision;

import android.app.Application;
import android.util.Log;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;

public class ParkVisionApplication extends Application {
    private static final String TAG = "ParkVisionApplication";

    @Override
    public void onCreate() {
        super.onCreate();
        
        // Initialize Firebase programmatically globally
        try {
            FirebaseOptions options = new FirebaseOptions.Builder()
                    .setApiKey("AIzaSyDlgoVxKiro1qjZDAnBDUdRZIZG1PifK_A")
                    .setApplicationId("1:837847778574:android:ffc251428ef30bdfaf835f")
                    .setProjectId("police-dispatch-ai")
                    .setStorageBucket("police-dispatch-ai.firebasestorage.app")
                    .build();
            if (FirebaseApp.getApps(this).isEmpty()) {
                FirebaseApp.initializeApp(this, options);
                Log.d(TAG, "Firebase initialized successfully.");
            }
        } catch (Exception e) {
            Log.e(TAG, "Firebase initialization failed: " + e.getMessage(), e);
        }
    }
}
