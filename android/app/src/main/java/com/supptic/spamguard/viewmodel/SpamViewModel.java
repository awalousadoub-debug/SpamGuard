package com.supptic.spamguard.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.supptic.spamguard.data.SpamRepository;
import com.supptic.spamguard.model.AnalysisResponse;
import com.supptic.spamguard.model.HealthResponse;
import com.supptic.spamguard.model.ModelMetrics;

public final class SpamViewModel extends AndroidViewModel {
    private final SpamRepository repository;
    private final MutableLiveData<UiState<AnalysisResponse>> analysisState = new MutableLiveData<>();
    private final MutableLiveData<UiState<HealthResponse>> healthState = new MutableLiveData<>();
    private final MutableLiveData<UiState<ModelMetrics>> metricsState = new MutableLiveData<>();

    public SpamViewModel(@NonNull Application application) {
        super(application);
        this.repository = new SpamRepository(application.getApplicationContext());
    }

    public LiveData<UiState<AnalysisResponse>> getAnalysisState() {
        return analysisState;
    }

    public LiveData<UiState<HealthResponse>> getHealthState() {
        return healthState;
    }

    public LiveData<UiState<ModelMetrics>> getMetricsState() {
        return metricsState;
    }

    public void analyze(String text) {
        String trimmed = text == null ? "" : text.trim();
        if (trimmed.isEmpty()) {
            analysisState.setValue(UiState.error("Le texte ne doit pas être vide."));
            return;
        }
        if (trimmed.length() > 1000) {
            analysisState.setValue(UiState.error("Le texte doit contenir au maximum 1 000 caractères."));
            return;
        }

        analysisState.setValue(UiState.loading());
        repository.analyze(trimmed, new SpamRepository.RepositoryCallback<AnalysisResponse>() {
            @Override
            public void onSuccess(AnalysisResponse data) {
                analysisState.setValue(UiState.success(data));
            }

            @Override
            public void onError(String message) {
                analysisState.setValue(UiState.error(message));
            }
        });
    }

    public void loadHealth() {
        healthState.setValue(UiState.loading());
        repository.getHealth(new SpamRepository.RepositoryCallback<HealthResponse>() {
            @Override
            public void onSuccess(HealthResponse data) {
                healthState.setValue(UiState.success(data));
            }

            @Override
            public void onError(String message) {
                healthState.setValue(UiState.error(message));
            }
        });
    }

    public void loadMetrics() {
        metricsState.setValue(UiState.loading());
        repository.getMetrics(new SpamRepository.RepositoryCallback<ModelMetrics>() {
            @Override
            public void onSuccess(ModelMetrics data) {
                metricsState.setValue(UiState.success(data));
            }

            @Override
            public void onError(String message) {
                metricsState.setValue(UiState.error(message));
            }
        });
    }
}
