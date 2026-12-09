package com.supptic.spamguard.data;

import android.content.Context;
import android.util.Log;

import com.supptic.spamguard.model.AnalysisRequest;
import com.supptic.spamguard.model.AnalysisResponse;
import com.supptic.spamguard.model.HealthResponse;
import com.supptic.spamguard.model.ModelMetrics;
import com.supptic.spamguard.network.RetrofitClient;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public final class SpamRepository {
    private static final String TAG = "SpamRepository";

    private final Context context;

    public SpamRepository() {
        this(null);
    }

    public SpamRepository(Context context) {
        this.context = context;
    }

    public interface RepositoryCallback<T> {
        void onSuccess(T data);
        void onError(String message);
    }

    public void analyze(String text, RepositoryCallback<AnalysisResponse> callback) {
        String baseUrl = RetrofitClient.getBaseUrl(context);
        RetrofitClient.getApi(context).analyze(new AnalysisRequest(text)).enqueue(new Callback<AnalysisResponse>() {
            @Override
            public void onResponse(Call<AnalysisResponse> call, Response<AnalysisResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body());
                } else {
                    callback.onError(httpError(response.code(), response.message()));
                }
            }

            @Override
            public void onFailure(Call<AnalysisResponse> call, Throwable throwable) {
                callback.onError(networkError(throwable, baseUrl));
            }
        });
    }

    public void getHealth(RepositoryCallback<HealthResponse> callback) {
        String baseUrl = RetrofitClient.getBaseUrl(context);
        RetrofitClient.getApi(context).getHealth().enqueue(new Callback<HealthResponse>() {
            @Override
            public void onResponse(Call<HealthResponse> call, Response<HealthResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body());
                } else {
                    callback.onError(httpError(response.code(), response.message()));
                }
            }

            @Override
            public void onFailure(Call<HealthResponse> call, Throwable throwable) {
                callback.onError(networkError(throwable, baseUrl));
            }
        });
    }

    public void getMetrics(RepositoryCallback<ModelMetrics> callback) {
        String baseUrl = RetrofitClient.getBaseUrl(context);
        RetrofitClient.getApi(context).getMetrics().enqueue(new Callback<ModelMetrics>() {
            @Override
            public void onResponse(Call<ModelMetrics> call, Response<ModelMetrics> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body());
                } else {
                    callback.onError(httpError(response.code(), response.message()));
                }
            }

            @Override
            public void onFailure(Call<ModelMetrics> call, Throwable throwable) {
                callback.onError(networkError(throwable, baseUrl));
            }
        });
    }

    private String networkError(Throwable throwable, String baseUrl) {
        String details = throwable.getMessage();
        String message = "Erreur de connexion (" + throwable.getClass().getSimpleName() + ")";
        if (details != null && !details.trim().isEmpty()) {
            message += " : " + details;
        }
        message += " — " + baseUrl;
        Log.e(TAG, message, throwable);
        return message;
    }

    private String httpError(int code, String description) {
        return "Erreur HTTP " + code
                + (description == null || description.trim().isEmpty()
                ? ""
                : " (" + description + ")");
    }
}
