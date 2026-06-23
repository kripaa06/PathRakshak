package com.example.parkvision;

import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import androidx.annotation.NonNull;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class NetworkClient {

    private static final String TAG = "NetworkClient";
    private static final String DEFAULT_BASE_URL = "https://police-dispatch-server.onrender.com/api";
    private static NetworkClient instance;

    private final OkHttpClient client;
    private String baseUrl = DEFAULT_BASE_URL;
    private String firebaseIdToken = null;

    private NetworkClient() {
        client = new OkHttpClient.Builder()
                .connectTimeout(15, TimeUnit.SECONDS)
                .readTimeout(15, TimeUnit.SECONDS)
                .writeTimeout(15, TimeUnit.SECONDS)
                .build();
    }

    public static synchronized NetworkClient getInstance() {
        if (instance == null) {
            instance = new NetworkClient();
        }
        return instance;
    }

    public void setBaseUrl(String url) {
        if (url != null && !url.isEmpty()) {
            this.baseUrl = url;
        }
    }

    public void setFirebaseIdToken(String token) {
        this.firebaseIdToken = token;
        Log.d(TAG, "Firebase ID Token set in NetworkClient");
    }

    public String getFirebaseIdToken() {
        return firebaseIdToken;
    }

    public boolean hasToken() {
        return firebaseIdToken != null && !firebaseIdToken.isEmpty();
    }

    private Request.Builder newRequest() {
        Request.Builder builder = new Request.Builder();
        if (firebaseIdToken != null) {
            builder.addHeader("Authorization", "Bearer " + firebaseIdToken);
        }
        builder.addHeader("Content-Type", "application/json");
        return builder;
    }

    // --- Endpoints mapping ---

    public void updateLocation(double lat, double lng, final ApiCallback callback) {
        String url = baseUrl + "/officers/location";
        String json = "{\"lat\":" + lat + ",\"lng\":" + lng + "}";
        RequestBody body = RequestBody.create(json, MediaType.parse("application/json; charset=utf-8"));

        Request request = newRequest()
                .url(url)
                .post(body)
                .build();

        executeCall(request, callback);
    }

    public void updateStatus(String status, final ApiCallback callback) {
        String url = baseUrl + "/officers/status";
        String json = "{\"status\":\"" + status + "\"}";
        RequestBody body = RequestBody.create(json, MediaType.parse("application/json; charset=utf-8"));

        Request request = newRequest()
                .url(url)
                .put(body)
                .build();

        executeCall(request, callback);
    }

    public void getHotspots(final ApiCallback callback) {
        String url = baseUrl + "/hotspots";

        Request request = newRequest()
                .url(url)
                .get()
                .build();

        executeCall(request, callback);
    }

    public void getCurrentAssignments(int officerId, final ApiCallback callback) {
        String url = baseUrl + "/assignments/current/" + officerId;

        Request request = newRequest()
                .url(url)
                .get()
                .build();

        executeCall(request, callback);
    }

    public void getAssignmentsHistory(int officerId, final ApiCallback callback) {
        String url = baseUrl + "/assignments/history/" + officerId;

        Request request = newRequest()
                .url(url)
                .get()
                .build();

        executeCall(request, callback);
    }


    public void acceptAssignment(int assignmentId, final ApiCallback callback) {
        String url = baseUrl + "/assignments/accept";
        String json = "{\"assignment_id\":" + assignmentId + "}";
        RequestBody body = RequestBody.create(json, MediaType.parse("application/json; charset=utf-8"));

        Request request = newRequest()
                .url(url)
                .post(body)
                .build();

        executeCall(request, callback);
    }

    public void declineAssignment(int assignmentId, String reason, final ApiCallback callback) {
        String url = baseUrl + "/assignments/decline";
        String json = "{\"assignment_id\":" + assignmentId + ",\"decline_reason\":\"" + reason + "\"}";
        RequestBody body = RequestBody.create(json, MediaType.parse("application/json; charset=utf-8"));

        Request request = newRequest()
                .url(url)
                .post(body)
                .build();

        executeCall(request, callback);
    }

    public void completeAssignment(int assignmentId, final ApiCallback callback) {
        String url = baseUrl + "/assignments/complete";
        String json = "{\"assignment_id\":" + assignmentId + "}";
        RequestBody body = RequestBody.create(json, MediaType.parse("application/json; charset=utf-8"));

        Request request = newRequest()
                .url(url)
                .post(body)
                .build();

        executeCall(request, callback);
    }

    public void getOfficers(final ApiCallback callback) {
        String url = baseUrl + "/officers";
        Request request = newRequest()
                .url(url)
                .get()
                .build();
        executeCall(request, callback);
    }

    public void getLeaderboard(final ApiCallback callback) {
        String url = baseUrl + "/performance/officers";
        Request request = newRequest()
                .url(url)
                .get()
                .build();
        executeCall(request, callback);
    }

    public void getAiRecommendations(final ApiCallback callback) {
        String url = baseUrl + "/deployment/recommendations";
        Request request = newRequest()
                .url(url)
                .get()
                .build();
        executeCall(request, callback);
    }

    // Helper call executor that handles running the callback on UI thread
    private void executeCall(Request request, final ApiCallback callback) {
        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(@NonNull Call call, @NonNull final IOException e) {
                Log.e(TAG, "Network request failed: " + e.getMessage());
                new Handler(Looper.getMainLooper()).post(new Runnable() {
                    @Override
                    public void run() {
                        callback.onFailure(e.getMessage());
                    }
                });
            }

            @Override
            public void onResponse(@NonNull Call call, @NonNull final Response response) throws IOException {
                final String responseData = response.body() != null ? response.body().string() : "";
                final int responseCode = response.code();
                new Handler(Looper.getMainLooper()).post(new Runnable() {
                    @Override
                    public void run() {
                        if (responseCode >= 200 && responseCode < 300) {
                            callback.onSuccess(responseData);
                        } else {
                            callback.onFailure("Server returned error code: " + responseCode + " - " + responseData);
                        }
                    }
                });
            }
        });
    }

    public interface ApiCallback {
        void onSuccess(String response);
        void onFailure(String error);
    }
}
