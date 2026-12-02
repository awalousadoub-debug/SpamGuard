package com.supptic.spamguard.network;

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public final class RetrofitClient {
    private static final String BASE_URL = "http://10.0.2.2:8000/";

    private static SpamApi api;

    private RetrofitClient() {
    }

    public static synchronized SpamApi getApi() {
        if (api == null) {
            Retrofit retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
            api = retrofit.create(SpamApi.class);
        }
        return api;
    }
}
