package com.example.parkvision;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

import java.util.ArrayList;
import java.util.List;

public class InteractiveMapView extends View {

    public static class Hotspot {
        public String name;
        public float x, y; // GPS Coordinates: x = Latitude, y = Longitude
        public String severity; // CRITICAL, HIGH, MEDIUM, LOW
        public int color;
        public String violationType;
        public String vehicleType;
        public double impactScore;

        public Hotspot(String name, float x, float y, String severity, int color, String violationType, String vehicleType, double impactScore) {
            this.name = name;
            this.x = x;
            this.y = y;
            this.severity = severity;
            this.color = color;
            this.violationType = violationType;
            this.vehicleType = vehicleType;
            this.impactScore = impactScore;
        }
    }

    private Paint roadPaint;
    private Paint roadBorderPaint;
    private Paint hotspotPaint;
    private Paint hotspotPulsePaint;
    private Paint officerPaint;
    private Paint routePaint;
    private Paint textPaint;
    private Paint labelPaint;
    private Paint gridPaint;

    private List<Hotspot> hotspots;
    
    // Officer GPS Location: Central Bengaluru
    private double officerLat = 12.9740;
    private double officerLng = 77.6050;
    
    // GPS Bounding Box
    private double minLat = 12.9200;
    private double maxLat = 12.9900;
    private double minLng = 77.5900;
    private double maxLng = 77.7600;
    
    // Pan and Zoom
    private float offsetX = 0;
    private float offsetY = 0;
    private float scaleFactor = 1.1f;
    private float lastTouchX;
    private float lastTouchY;
    
    // Animation pulsing variables
    private float pulseRadius = 0f;
    private boolean growing = true;

    // Selected Hotspot for navigation simulation
    private Hotspot activeDestination = null;
    private boolean showRoute = false;
    private float routeProgress = 0f;

    public interface OnHotspotClickListener {
        void onHotspotClicked(Hotspot hotspot);
    }

    private OnHotspotClickListener listener;

    public InteractiveMapView(Context context) {
        super(context);
        init();
    }

    public InteractiveMapView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public InteractiveMapView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    public void setOnHotspotClickListener(OnHotspotClickListener listener) {
        this.listener = listener;
    }

    private void init() {
        roadPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        roadPaint.setColor(Color.parseColor("#1E293B"));
        roadPaint.setStyle(Paint.Style.STROKE);
        roadPaint.setStrokeWidth(14f);
        roadPaint.setStrokeCap(Paint.Cap.ROUND);

        roadBorderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        roadBorderPaint.setColor(Color.parseColor("#0F172A"));
        roadBorderPaint.setStyle(Paint.Style.STROKE);
        roadBorderPaint.setStrokeWidth(18f);
        roadBorderPaint.setStrokeCap(Paint.Cap.ROUND);

        hotspotPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        hotspotPaint.setStyle(Paint.Style.FILL);

        hotspotPulsePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        hotspotPulsePaint.setStyle(Paint.Style.FILL);

        officerPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        officerPaint.setColor(Color.parseColor("#1E70FF")); // Neon Blue
        officerPaint.setStyle(Paint.Style.FILL);

        routePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        routePaint.setColor(Color.parseColor("#3B82F6")); // glowing path blue
        routePaint.setStyle(Paint.Style.STROKE);
        routePaint.setStrokeWidth(8f);
        routePaint.setStrokeJoin(Paint.Join.ROUND);
        routePaint.setStrokeCap(Paint.Cap.ROUND);

        textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        textPaint.setColor(Color.WHITE);
        textPaint.setTextSize(20f);
        textPaint.setTextAlign(Paint.Align.CENTER);

        labelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        labelPaint.setColor(Color.parseColor("#475569"));
        labelPaint.setTextSize(22f);
        labelPaint.setTextAlign(Paint.Align.CENTER);
        labelPaint.setFakeBoldText(true);
        
        gridPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        gridPaint.setColor(Color.parseColor("#0A0F1D"));
        gridPaint.setStrokeWidth(1.2f);

        hotspots = new ArrayList<>();
    }

    public List<Hotspot> getHotspots() {
        return hotspots;
    }

    public void setHotspots(List<Hotspot> hotspots) {
        this.hotspots = hotspots;
        if (activeDestination != null) {
            centerOnHotspot(activeDestination);
        }
        invalidate();
    }

    public void setNavigationDestination(Hotspot hotspot) {
        this.activeDestination = hotspot;
        this.showRoute = (hotspot != null);
        this.routeProgress = 0f;
        if (hotspot != null) {
            centerOnHotspot(hotspot);
        }
        invalidate();
    }

    private void centerOnHotspot(Hotspot h) {
        post(new Runnable() {
            @Override
            public void run() {
                float hx = getScreenX(h.y);
                float hy = getScreenY(h.x);
                offsetX = getWidth() / 2f - hx;
                offsetY = getHeight() / 2f - hy;
                invalidate();
            }
        });
    }

    private float getScreenX(double longitude) {
        double range = maxLng - minLng;
        double relativePos = (longitude - minLng) / range;
        return (float) (relativePos * getWidth() * 2.5f);
    }

    private float getScreenY(double latitude) {
        double range = maxLat - minLat;
        double relativePos = (latitude - minLat) / range;
        return (float) ((1.0 - relativePos) * getHeight() * 2.5f);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        canvas.save();
        canvas.translate(offsetX + getWidth()/2f, offsetY + getHeight()/2f);
        canvas.scale(scaleFactor, scaleFactor);
        canvas.translate(-getWidth()/2f, -getHeight()/2f);

        // 1. Draw Grid Lines
        drawGrid(canvas);

        // 2. Draw Roads
        drawRoadSystem(canvas, roadBorderPaint);
        drawRoadSystem(canvas, roadPaint);

        // 3. Labels
        drawNeighborhoodLabels(canvas);

        // 4. Navigation path
        if (showRoute && activeDestination != null) {
            drawRoute(canvas);
        }

        // 5. Hotspots
        drawHotspots(canvas);

        // 6. Officer position
        drawOfficer(canvas);

        canvas.restore();

        updateAnimationState();
    }

    private void drawGrid(Canvas canvas) {
        int step = 60;
        float width = getWidth() * 3f;
        float height = getHeight() * 3f;

        for (float i = -width; i < width; i += step) {
            canvas.drawLine(i, -height, i, height, gridPaint);
        }
        for (float j = -height; j < height; j += step) {
            canvas.drawLine(-width, j, width, j, gridPaint);
        }
    }

    private void drawRoadSystem(Canvas canvas, Paint paint) {
        // MG Road
        canvas.drawLine(getScreenX(77.6010), getScreenY(12.9745), getScreenX(77.6150), getScreenY(12.9760), paint);
        // Brigade Road
        canvas.drawLine(getScreenX(77.6070), getScreenY(12.9745), getScreenX(77.6075), getScreenY(12.9640), paint);
        // Residency Road
        canvas.drawLine(getScreenX(77.6010), getScreenY(12.9710), getScreenX(77.6110), getScreenY(12.9730), paint);
        // Richmond Road
        canvas.drawLine(getScreenX(77.5970), getScreenY(12.9680), getScreenX(77.6130), getScreenY(12.9695), paint);
        // 100 Feet Road Indiranagar
        canvas.drawLine(getScreenX(77.6390), getScreenY(12.9780), getScreenX(77.6380), getScreenY(12.9600), paint);
        // Koramangala 80 Feet Road
        canvas.drawLine(getScreenX(77.6220), getScreenY(12.9420), getScreenX(77.6180), getScreenY(12.9300), paint);
        // Commercial Street
        canvas.drawLine(getScreenX(77.6050), getScreenY(12.9820), getScreenX(77.6120), getScreenY(12.9822), paint);
        // Whitefield Link
        canvas.drawLine(getScreenX(77.6150), getScreenY(12.9760), getScreenX(77.7450), getScreenY(12.9690), paint);
        canvas.drawLine(getScreenX(77.7450), getScreenY(12.9690), getScreenX(77.7550), getScreenY(12.9710), paint);
    }

    private void drawNeighborhoodLabels(Canvas canvas) {
        android.content.SharedPreferences prefs = getContext().getSharedPreferences("ParkVisionPrefs", android.content.Context.MODE_PRIVATE);
        boolean isKannada = "kn".equals(prefs.getString("app_language", "en"));
        canvas.drawText(TranslationUtils.translate("BENGALURU CENTRAL", isKannada), getScreenX(77.6030), getScreenY(12.9780), labelPaint);
        canvas.drawText(TranslationUtils.translate("INDIRANAGAR PRECINCT", isKannada), getScreenX(77.6380), getScreenY(12.9810), labelPaint);
        canvas.drawText(TranslationUtils.translate("KORAMANGALA SECTOR", isKannada), getScreenX(77.6220), getScreenY(12.9460), labelPaint);
        canvas.drawText(TranslationUtils.translate("WHITEFIELD ZONE", isKannada), getScreenX(77.7480), getScreenY(12.9730), labelPaint);
    }

    private void drawRoute(Canvas canvas) {
        Path path = new Path();
        float ox = getScreenX(officerLng);
        float oy = getScreenY(officerLat);
        float tx = getScreenX(activeDestination.y);
        float ty = getScreenY(activeDestination.x);

        path.moveTo(ox, oy);
        
        float pivotX = tx;
        float pivotY = oy;

        path.lineTo(pivotX, pivotY);
        path.lineTo(tx, ty);

        canvas.drawPath(path, routePaint);

        // Pulsing navigation dot
        Paint arrowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        arrowPaint.setColor(Color.parseColor("#00F5D4"));
        arrowPaint.setStyle(Paint.Style.FILL);
        
        float currentX = ox + (pivotX - ox) * Math.min(1.0f, routeProgress * 2.0f);
        float currentY = oy;
        if (routeProgress > 0.5f) {
            currentY = pivotY + (ty - pivotY) * Math.min(1.0f, (routeProgress - 0.5f) * 2.0f);
            currentX = pivotX;
        }

        canvas.drawCircle(currentX, currentY, 9f, arrowPaint);
    }

    private void drawHotspots(Canvas canvas) {
        android.content.SharedPreferences prefs = getContext().getSharedPreferences("ParkVisionPrefs", android.content.Context.MODE_PRIVATE);
        boolean isKannada = "kn".equals(prefs.getString("app_language", "en"));
        for (Hotspot hotspot : hotspots) {
            float hx = getScreenX(hotspot.y);
            float hy = getScreenY(hotspot.x);

            // Pulsing circle
            hotspotPulsePaint.setColor(hotspot.color);
            hotspotPulsePaint.setAlpha((int) (60 * (1.0f - (pulseRadius / 30.0f))));
            canvas.drawCircle(hx, hy, 12 + pulseRadius, hotspotPulsePaint);

            // Solid pin
            hotspotPaint.setColor(hotspot.color);
            canvas.drawCircle(hx, hy, 10f, hotspotPaint);

            // Info label box
            Paint bgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            bgPaint.setColor(Color.parseColor("#E0020617"));
            
            // Draw card layout above hotspot
            canvas.drawRect(hx - 70, hy - 50, hx + 70, hy - 20, bgPaint);

            Paint labelTxt = new Paint(Paint.ANTI_ALIAS_FLAG);
            labelTxt.setColor(Color.WHITE);
            labelTxt.setTextSize(14f);
            labelTxt.setTextAlign(Paint.Align.CENTER);
            labelTxt.setFakeBoldText(true);
            
            int score = (int) (hotspot.impactScore * 100);
            if (score == 980) score = 920; // KR Market severity
            String severityTrans = TranslationUtils.translate(hotspot.severity, isKannada);
            canvas.drawText(severityTrans + " (" + score + ")", hx, hy - 31f, labelTxt);
        }
    }

    private void drawOfficer(Canvas canvas) {
        float ox = getScreenX(officerLng);
        float oy = getScreenY(officerLat);

        // Pulse ring
        Paint officerPulse = new Paint(Paint.ANTI_ALIAS_FLAG);
        officerPulse.setColor(Color.parseColor("#3B82F6"));
        officerPulse.setStyle(Paint.Style.STROKE);
        officerPulse.setStrokeWidth(2f);
        officerPulse.setAlpha((int) (200 * (1.0f - (pulseRadius / 30.0f))));
        canvas.drawCircle(ox, oy, 6 + pulseRadius, officerPulse);

        // Blue circle
        canvas.drawCircle(ox, oy, 10f, officerPaint);
        
        Paint innerPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        innerPaint.setColor(Color.parseColor("#020617"));
        canvas.drawCircle(ox, oy, 4f, innerPaint);
    }

    private void updateAnimationState() {
        if (growing) {
            pulseRadius += 0.5f;
            if (pulseRadius > 30f) growing = false;
        } else {
            pulseRadius -= 0.5f;
            if (pulseRadius < 3f) growing = true;
        }

        if (showRoute) {
            routeProgress += 0.003f;
            if (routeProgress > 1.0f) routeProgress = 0f;
        }

        postInvalidateOnAnimation();
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        float touchX = event.getX();
        float touchY = event.getY();

        switch (event.getAction()) {
            case MotionEvent.ACTION_DOWN:
                lastTouchX = touchX;
                lastTouchY = touchY;
                break;
            case MotionEvent.ACTION_MOVE:
                float dx = touchX - lastTouchX;
                float dy = touchY - lastTouchY;
                
                offsetX += dx;
                offsetY += dy;
                
                lastTouchX = touchX;
                lastTouchY = touchY;
                invalidate();
                break;
            case MotionEvent.ACTION_UP:
                float mapX = (touchX - (offsetX + getWidth()/2f)) / scaleFactor + getWidth()/2f;
                float mapY = (touchY - (offsetY + getHeight()/2f)) / scaleFactor + getHeight()/2f;

                for (Hotspot hotspot : hotspots) {
                    float hx = getScreenX(hotspot.y);
                    float hy = getScreenY(hotspot.x);
                    float dist = (float) Math.sqrt(Math.pow(mapX - hx, 2) + Math.pow(mapY - hy, 2));
                    if (dist < 32f) {
                        if (listener != null) {
                            listener.onHotspotClicked(hotspot);
                        }
                        return true;
                    }
                }
                break;
        }
        return true;
    }
}
