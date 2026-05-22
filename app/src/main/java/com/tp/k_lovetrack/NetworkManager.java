package com.tp.k_lovetrack;

import android.os.Handler;
import android.os.Looper;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class NetworkManager {
    private static final ExecutorService executor = Executors.newSingleThreadExecutor();
    private static final Handler mainHandler = new Handler(Looper.getMainLooper());

    public interface OnRequestCompleteCallback {
        void onSuccess(String jsonResponse);
        void onError(Exception e);
    }

    public static void sendGetRequest(final String urlString, final OnRequestCompleteCallback callback) {
        executor.execute(() -> {
            HttpURLConnection urlConnection = null;
            try {
                URL url = new URL(urlString);
                urlConnection = (HttpURLConnection) url.openConnection();
                urlConnection.setRequestMethod("GET");
                urlConnection.setConnectTimeout(5000);

                if (urlConnection.getResponseCode() == HttpURLConnection.HTTP_OK) {
                    BufferedReader in = new BufferedReader(new InputStreamReader(urlConnection.getInputStream()));
                    StringBuilder response = new StringBuilder();
                    String line;
                    while ((line = in.readLine()) != null) { response.append(line); }
                    in.close();
                    String result = response.toString();
                    mainHandler.post(() -> callback.onSuccess(result));
                } else {
                    throw new Exception("Erreur HTTP : " + urlConnection.getResponseCode());
                }
            } catch (Exception e) {
                mainHandler.post(() -> callback.onError(e));
            } finally {
                if (urlConnection != null) urlConnection.disconnect();
            }
        });
    }
}