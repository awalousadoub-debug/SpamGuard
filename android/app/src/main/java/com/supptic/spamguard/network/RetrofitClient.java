package com.supptic.spamguard.network;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public final class RetrofitClient {
    public static final String DEFAULT_BASE_URL = "https://spamguard.sikapal.org/";
    private static final String PREFS_NAME = "spamguard_network_prefs";
    private static final String KEY_SERVER_URL = "server_url";

    private static SpamApi api;
    private static String currentBaseUrl;

    private RetrofitClient() {
    }

    public static String getBaseUrl(Context context) {
        if (context == null) {
            return currentBaseUrl != null ? currentBaseUrl : DEFAULT_BASE_URL;
        }
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        return prefs.getString(KEY_SERVER_URL, DEFAULT_BASE_URL);
    }

    public static void setBaseUrl(Context context, String url) {
        String formatted = formatUrl(url);
        if (context != null) {
            context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                    .edit()
                    .putString(KEY_SERVER_URL, formatted)
                    .apply();
        }
        synchronized (RetrofitClient.class) {
            currentBaseUrl = formatted;
            api = null;
        }
    }

    public static String formatUrl(String url) {
        if (url == null || url.trim().isEmpty()) {
            return DEFAULT_BASE_URL;
        }
        String trimmed = url.trim();
        if (!trimmed.startsWith("http://") && !trimmed.startsWith("https://")) {
            trimmed = "http://" + trimmed;
        }
        if (!trimmed.endsWith("/")) {
            trimmed = trimmed + "/";
        }
        return trimmed;
    }

    public static synchronized SpamApi getApi(Context context) {
        String baseUrl = getBaseUrl(context);
        if (api == null || currentBaseUrl == null || !currentBaseUrl.equals(baseUrl)) {
            currentBaseUrl = baseUrl;
            OkHttpClient client = new OkHttpClient.Builder()
                    .connectTimeout(10, TimeUnit.SECONDS)
                    .readTimeout(10, TimeUnit.SECONDS)
                    .build();
            Retrofit retrofit = new Retrofit.Builder()
                    .baseUrl(currentBaseUrl)
                    .client(client)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
            api = retrofit.create(SpamApi.class);
        }
        return api;
    }

    public static synchronized SpamApi getApi() {
        return getApi(null);
    }
}
