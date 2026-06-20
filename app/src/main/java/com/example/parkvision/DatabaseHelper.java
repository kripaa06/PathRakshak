package com.example.parkvision;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "parkvision.db";
    private static final int DATABASE_VERSION = 2;

    // Table names
    private static final String TABLE_HOTSPOTS = "hotspots";
    private static final String TABLE_PERFORMANCE = "performance";
    private static final String TABLE_NOTIFICATIONS = "notifications";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // 1. Create Hotspots Table
        db.execSQL("CREATE TABLE " + TABLE_HOTSPOTS + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "name TEXT, " +
                "x REAL, " +
                "y REAL, " +
                "severity TEXT, " +
                "color INTEGER, " +
                "violation_type TEXT, " +
                "vehicle_type TEXT, " +
                "impact_score REAL, " +
                "status TEXT)"); // ACTIVE, ASSIGNED, COMPLETED, DECLINED

        // 2. Create Performance Table
        db.execSQL("CREATE TABLE " + TABLE_PERFORMANCE + " (" +
                "stat_key TEXT PRIMARY KEY, " +
                "stat_value TEXT)");

        // 3. Create Notifications Table
        db.execSQL("CREATE TABLE " + TABLE_NOTIFICATIONS + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "timestamp TEXT, " +
                "message TEXT)");

        // Populate Default Data
        populateDefaultData(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_HOTSPOTS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_PERFORMANCE);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NOTIFICATIONS);
        onCreate(db);
    }

    private void populateDefaultData(SQLiteDatabase db) {
        // Populate Hotspots with real geographical GPS coordinates (Latitude, Longitude) of Bengaluru
        insertHotspot(db, "MG Road Junction", 12.9756f, 77.6067f, "CRITICAL", 0xFFFF4D6D, "Double-Decker Bus Parked Illegally", "Heavy Vehicle", 9.8, "ASSIGNED");
        insertHotspot(db, "Indiranagar 100ft Road", 12.9647f, 77.6385f, "HIGH", 0xFFFF9F1C, "SUV Double Parking", "Four Wheeler", 8.2, "ACTIVE");
        insertHotspot(db, "Koramangala 5th Block", 12.9348f, 77.6203f, "MEDIUM", 0xFFFFD166, "Auto-rickshaw Congesting Lane", "Three Wheeler", 6.1, "ACTIVE");
        insertHotspot(db, "Whitefield Main Road", 12.9698f, 77.7499f, "LOW", 0xFF06D6A0, "Delivery Bike on Footpath", "Two Wheeler", 3.4, "ACTIVE");
        insertHotspot(db, "Commercial Street", 12.9822f, 77.6083f, "HIGH", 0xFFFF9F1C, "Cargo Truck Blocking Loading Bay", "Heavy Vehicle", 7.9, "ACTIVE");
        insertHotspot(db, "Brigade Road Crossing", 12.9739f, 77.6071f, "MEDIUM", 0xFFFFD166, "Sedan Parking in No-Parking Zone", "Four Wheeler", 5.5, "ACTIVE");

        // Populate Performance Data
        insertPerformance(db, "violations_resolved", "14");
        insertPerformance(db, "avg_response_time", "3.2");
        insertPerformance(db, "acceptance_rate", "96.4");
        insertPerformance(db, "reliability_rating", "9.4");

        // Populate Notifications
        insertNotification(db, "11:42 AM", "Priority clearance completed at Brigade Road. Hotspot closed.");
        insertNotification(db, "10:15 AM", "New high-risk zone predicted at Koramangala 5th Block for 12:30 PM.");
        insertNotification(db, "08:00 AM", "Shift logs activated. Secure GPS connection established.");
    }

    private void insertHotspot(SQLiteDatabase db, String name, float x, float y, String severity, int color, String violation, String vehicle, double impact, String status) {
        ContentValues cv = new ContentValues();
        cv.put("name", name);
        cv.put("x", x);
        cv.put("y", y);
        cv.put("severity", severity);
        cv.put("color", color);
        cv.put("violation_type", violation);
        cv.put("vehicle_type", vehicle);
        cv.put("impact_score", impact);
        cv.put("status", status);
        db.insert(TABLE_HOTSPOTS, null, cv);
    }

    private void insertPerformance(SQLiteDatabase db, String key, String value) {
        ContentValues cv = new ContentValues();
        cv.put("stat_key", key);
        cv.put("stat_value", value);
        db.insert(TABLE_PERFORMANCE, null, cv);
    }

    private void insertNotification(SQLiteDatabase db, String timestamp, String message) {
        ContentValues cv = new ContentValues();
        cv.put("timestamp", timestamp);
        cv.put("message", message);
        db.insert(TABLE_NOTIFICATIONS, null, cv);
    }

    // Public API Methods

    public List<InteractiveMapView.Hotspot> getActiveHotspots() {
        List<InteractiveMapView.Hotspot> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_HOTSPOTS + " WHERE status = 'ACTIVE' OR status = 'ASSIGNED'", null);

        if (cursor.moveToFirst()) {
            do {
                InteractiveMapView.Hotspot h = new InteractiveMapView.Hotspot(
                        cursor.getString(cursor.getColumnIndexOrThrow("name")),
                        cursor.getFloat(cursor.getColumnIndexOrThrow("x")),
                        cursor.getFloat(cursor.getColumnIndexOrThrow("y")),
                        cursor.getString(cursor.getColumnIndexOrThrow("severity")),
                        cursor.getInt(cursor.getColumnIndexOrThrow("color")),
                        cursor.getString(cursor.getColumnIndexOrThrow("violation_type")),
                        cursor.getString(cursor.getColumnIndexOrThrow("vehicle_type")),
                        cursor.getDouble(cursor.getColumnIndexOrThrow("impact_score"))
                );
                list.add(h);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    public InteractiveMapView.Hotspot getActiveAssignment() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_HOTSPOTS + " WHERE status = 'ASSIGNED' LIMIT 1", null);
        InteractiveMapView.Hotspot h = null;

        if (cursor.moveToFirst()) {
            h = new InteractiveMapView.Hotspot(
                    cursor.getString(cursor.getColumnIndexOrThrow("name")),
                    cursor.getFloat(cursor.getColumnIndexOrThrow("x")),
                    cursor.getFloat(cursor.getColumnIndexOrThrow("y")),
                    cursor.getString(cursor.getColumnIndexOrThrow("severity")),
                    cursor.getInt(cursor.getColumnIndexOrThrow("color")),
                    cursor.getString(cursor.getColumnIndexOrThrow("violation_type")),
                    cursor.getString(cursor.getColumnIndexOrThrow("vehicle_type")),
                    cursor.getDouble(cursor.getColumnIndexOrThrow("impact_score"))
            );
        }
        cursor.close();
        return h;
    }

    public void updateHotspotStatus(String name, String status) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("status", status);
        db.update(TABLE_HOTSPOTS, cv, "name = ?", new String[]{name});
    }

    public String getPerformanceValue(String key) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT stat_value FROM " + TABLE_PERFORMANCE + " WHERE stat_key = ?", new String[]{key});
        String val = "";
        if (cursor.moveToFirst()) {
            val = cursor.getString(0);
        }
        cursor.close();
        return val;
    }

    public void setPerformanceValue(String key, String value) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("stat_value", value);
        db.update(TABLE_PERFORMANCE, cv, "stat_key = ?", new String[]{key});
    }

    public void incrementViolationsResolved(String locationName) {
        SQLiteDatabase db = this.getWritableDatabase();

        // 1. Mark hotspot as completed
        ContentValues cv = new ContentValues();
        cv.put("status", "COMPLETED");
        db.update(TABLE_HOTSPOTS, cv, "name = ?", new String[]{locationName});

        // 2. Increment count
        int currentResolved = Integer.parseInt(getPerformanceValue("violations_resolved"));
        currentResolved++;
        setPerformanceValue("violations_resolved", String.valueOf(currentResolved));

        // 3. Improve reliability score slightly
        double rel = Double.parseDouble(getPerformanceValue("reliability_rating"));
        if (rel < 10.0) {
            rel = Math.min(10.0, rel + 0.1);
            setPerformanceValue("reliability_rating", String.format("%.1f", rel));
        }

        // Add Notification
        insertNotification(db, "Just now", "Officer cleared violation at " + locationName);
    }

    public void recordDecline(String locationName, String reason) {
        SQLiteDatabase db = this.getWritableDatabase();

        // 1. Mark hotspot as declined
        ContentValues cv = new ContentValues();
        cv.put("status", "DECLINED");
        db.update(TABLE_HOTSPOTS, cv, "name = ?", new String[]{locationName});

        // 2. Decrease acceptance rate slightly
        double rate = Double.parseDouble(getPerformanceValue("acceptance_rate"));
        rate = Math.max(0.0, rate - 2.5);
        setPerformanceValue("acceptance_rate", String.format("%.1f", rate));

        // 3. Decrease reliability rating slightly
        double rel = Double.parseDouble(getPerformanceValue("reliability_rating"));
        rel = Math.max(0.0, rel - 0.3);
        setPerformanceValue("reliability_rating", String.format("%.1f", rel));

        // Add Notification
        insertNotification(db, "Just now", "Declined " + locationName + ". Auditing reason: " + reason);
    }

    public List<NotificationItem> getNotifications() {
        List<NotificationItem> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_NOTIFICATIONS + " ORDER BY id DESC LIMIT 10", null);

        if (cursor.moveToFirst()) {
            do {
                list.add(new NotificationItem(
                        cursor.getString(cursor.getColumnIndexOrThrow("timestamp")),
                        cursor.getString(cursor.getColumnIndexOrThrow("message"))
                ));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }
}
