package com.supptic.spamguard.data;

import com.supptic.spamguard.model.AnalysisRequest;
import com.supptic.spamguard.model.AnalysisResponse;
import com.supptic.spamguard.model.HealthResponse;
import com.supptic.spamguard.model.ModelMetrics;
import com.supptic.spamguard.network.RetrofitClient;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public final class SpamRepository {
    public interface RepositoryCallback<T> {
        void onSuccess(T data);
        void onError(String message);
    }

    public void analyze(String text, RepositoryCallback<AnalysisResponse> callback) {
        RetrofitClient.getApi().analyze(new AnalysisRequest(text)).enqueue(new Callback<AnalysisResponse>() {
            @Override
            public void onResponse(Call<AnalysisResponse> call, Response<AnalysisResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body());
                } else {
                    callback.onError("Erreur API " + response.code());
                }
            }

            @Override
            public void onFailure(Call<AnalysisResponse> call, Throwable throwable) {
                callback.onError("Impossible de joindre le serveur");
            }
        });
    }

    public void getHealth(RepositoryCallback<HealthResponse> callback) {
        RetrofitClient.getApi().getHealth().enqueue(new Callback<HealthResponse>() {
            @Override
            public void onResponse(Call<HealthResponse> call, Response<HealthResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body());
                } else {
                    callback.onError("Erreur API " + response.code());
                }
            }

            @Override
            public void onFailure(Call<HealthResponse> call, Throwable throwable) {
                callback.onError("Impossible de joindre le serveur");
            }
        });
    }

    public void getMetrics(RepositoryCallback<ModelMetrics> callback) {
        RetrofitClient.getApi().getMetrics().enqueue(new Callback<ModelMetrics>() {
            @Override
            public void onResponse(Call<ModelMetrics> call, Response<ModelMetrics> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body());
                } else {
                    callback.onError("Erreur API " + response.code());
                }
            }

            @Override
            public void onFailure(Call<ModelMetrics> call, Throwable throwable) {
                callback.onError("Impossible de joindre le serveur");
            }
        });
    }
}
