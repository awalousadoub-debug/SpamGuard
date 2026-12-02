package com.supptic.spamguard.network;

import com.supptic.spamguard.model.AnalysisRequest;
import com.supptic.spamguard.model.AnalysisResponse;
import com.supptic.spamguard.model.HealthResponse;
import com.supptic.spamguard.model.ModelMetrics;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;

public interface SpamApi {
    @GET("api/sante")
    Call<HealthResponse> getHealth();

    @GET("api/modele")
    Call<ModelMetrics> getMetrics();

    @POST("api/analyser")
    Call<AnalysisResponse> analyze(@Body AnalysisRequest request);
}
