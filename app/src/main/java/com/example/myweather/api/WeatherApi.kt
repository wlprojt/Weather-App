package com.example.myweather.api

import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

interface WeatherApi {

    @GET("data/2.5/weather")
    suspend fun getWeather(
        @Query("q") city: String,
        @Query("appid") apiKey: String,
        @Query("units") units: String = "metric" // default Celsius
    ): Response<WeatherModel>

    @GET("data/2.5/weather")
    suspend fun getWeatherByCoords(
        @Query("lat") latitude: String,
        @Query("lon") longitude: String,
        @Query("appid") apiKey: String,
        @Query("units") units: String = "metric"  // Celsius by default
    ): Response<WeatherModel>
}