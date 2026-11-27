package com.example.studyflow.api;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.GET;

public interface ApiService {
    @GET("https://zenquotes.io/api/random")
    Call<List<Quote>> randomQuote();

    // Sidi Bouzid coordinates
    @GET("https://api.open-meteo.com/v1/forecast?latitude=35.04&longitude=9.49&current_weather=true")
    Call<WeatherResponse> weather();
}
