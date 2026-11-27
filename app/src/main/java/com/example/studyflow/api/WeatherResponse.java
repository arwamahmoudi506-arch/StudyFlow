package com.example.studyflow.api;

import com.google.gson.annotations.SerializedName;

public class WeatherResponse {
    @SerializedName("current_weather")
    public Current current;

    public static class Current {
        public double temperature;
        public int weathercode;
    }
}
