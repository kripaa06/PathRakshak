package com.example.parkvision;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.util.AttributeSet;
import android.view.View;

public class RadarChartView extends View {

    private Paint gridPaint;
    private Paint dataPaint;
    private Paint dataGlowPaint;
    private Paint textPaint;
    
    // Data values on 5 axes (from 0.0 to 1.0)
    // Axes: 0=Response Speed, 1=Reliability, 2=High, 3=Task Completion, 4=Acceptance
    private float[] values = {0.85f, 0.96f, 0.92f, 0.94f, 0.88f};
    private String[] labels = {"Response Speed", "Reliability", "High Impact", "Task Completion", "Acceptance"};

    public RadarChartView(Context context) {
        super(context);
        init();
    }

    public RadarChartView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public RadarChartView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        gridPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        gridPaint.setColor(Color.parseColor("#1E293B"));
        gridPaint.setStyle(Paint.Style.STROKE);
        gridPaint.setStrokeWidth(2f);

        dataPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        dataPaint.setColor(Color.parseColor("#00F5D4")); // Cyan
        dataPaint.setStyle(Paint.Style.STROKE);
        dataPaint.setStrokeWidth(4f);

        dataGlowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        dataGlowPaint.setColor(Color.parseColor("#3000F5D4")); // Translucent Cyan
        dataGlowPaint.setStyle(Paint.Style.FILL);

        textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        textPaint.setColor(Color.parseColor("#94A3B8"));
        textPaint.setTextSize(18f);
        textPaint.setFakeBoldText(true);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        int centerX = getWidth() / 2;
        int centerY = getHeight() / 2;
        float maxRadius = Math.min(getWidth(), getHeight()) / 2f * 0.7f;

        // 1. Draw Concentric Grid Pentagons
        int levels = 4;
        for (int i = 1; i <= levels; i++) {
            float radius = maxRadius * (i / (float) levels);
            drawPentagon(canvas, centerX, centerY, radius, gridPaint);
        }

        // 2. Draw Axis Lines
        android.content.SharedPreferences prefs = getContext().getSharedPreferences("ParkVisionPrefs", Context.MODE_PRIVATE);
        boolean isKannada = "kn".equals(prefs.getString("app_language", "en"));
        
        String[] localizedLabels = new String[5];
        if (isKannada) {
            localizedLabels[0] = "ಪ್ರತಿಕ್ರಿಯೆ ವೇಗ";
            localizedLabels[1] = "ವಿಶ್ವಾಸಾರ್ಹತೆ";
            localizedLabels[2] = "ಹೆಚ್ಚಿನ ಪರಿಣಾಮ";
            localizedLabels[3] = "ಕಾರ್ಯ ಪೂರ್ಣಗೊಳಿಸುವಿಕೆ";
            localizedLabels[4] = "ಸ್ವೀಕಾರ";
        } else {
            localizedLabels = labels;
        }

        for (int j = 0; j < 5; j++) {
            double angle = Math.toRadians(j * 72 - 90);
            float x = (float) (centerX + maxRadius * Math.cos(angle));
            float y = (float) (centerY + maxRadius * Math.sin(angle));
            canvas.drawLine(centerX, centerY, x, y, gridPaint);

            // Draw labels
            float labelRadius = maxRadius + 32f;
            float lx = (float) (centerX + labelRadius * Math.cos(angle));
            float ly = (float) (centerY + labelRadius * Math.sin(angle));

            // Alignments helper
            if (j == 0) {
                textPaint.setTextAlign(Paint.Align.CENTER);
                ly += 4f;
            } else if (j == 1 || j == 2) {
                textPaint.setTextAlign(Paint.Align.LEFT);
                lx += 6f;
            } else {
                textPaint.setTextAlign(Paint.Align.RIGHT);
                lx -= 6f;
            }
            canvas.drawText(localizedLabels[j], lx, ly + 8f, textPaint);
        }

        // 3. Draw Performance Polygon (translucent fill & solid border)
        Path path = new Path();
        for (int k = 0; k < 5; k++) {
            double angle = Math.toRadians(k * 72 - 90);
            float radius = maxRadius * values[k];
            float x = (float) (centerX + radius * Math.cos(angle));
            float y = (float) (centerY + radius * Math.sin(angle));

            if (k == 0) {
                path.moveTo(x, y);
            } else {
                path.lineTo(x, y);
            }
        }
        path.close();

        canvas.drawPath(path, dataGlowPaint);
        canvas.drawPath(path, dataPaint);

        // 4. Draw vertices glowing pins
        Paint pinPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        pinPaint.setColor(Color.WHITE);
        pinPaint.setStyle(Paint.Style.FILL);

        for (int k = 0; k < 5; k++) {
            double angle = Math.toRadians(k * 72 - 90);
            float radius = maxRadius * values[k];
            float x = (float) (centerX + radius * Math.cos(angle));
            float y = (float) (centerY + radius * Math.sin(angle));

            canvas.drawCircle(x, y, 6f, pinPaint);
        }
    }

    private void drawPentagon(Canvas canvas, int cx, int cy, float radius, Paint paint) {
        Path path = new Path();
        for (int i = 0; i < 5; i++) {
            double angle = Math.toRadians(i * 72 - 90);
            float x = (float) (cx + radius * Math.cos(angle));
            float y = (float) (cy + radius * Math.sin(angle));

            if (i == 0) {
                path.moveTo(x, y);
            } else {
                path.lineTo(x, y);
            }
        }
        path.close();
        canvas.drawPath(path, paint);
    }

    public void setPerformanceValues(float[] newValues) {
        if (newValues != null && newValues.length == 5) {
            this.values = newValues;
            invalidate();
        }
    }
}
