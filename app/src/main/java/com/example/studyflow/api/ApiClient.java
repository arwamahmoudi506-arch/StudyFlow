package com.example.studyflow.api;

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class ApiClient {
    private static ApiService instance;

    public static ApiService get() {
        if (instance == null) {
            instance = new Retrofit.Builder()
                    .baseUrl("https://zenquotes.io/")
                    .addConverterFactory(GsonConverterFactory.create())
                    .build()
                    .create(ApiService.class);
        }
        return instance;
    }
}
