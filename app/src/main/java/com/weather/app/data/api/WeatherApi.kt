package com.weather.app.data.api

import com.weather.app.data.model.ForecastResponse
import com.weather.app.data.model.GeoResponse
import retrofit2.http.GET
import retrofit2.http.Query

/** Геокодинг Open-Meteo: поиск городов по названию. */
interface GeoApi {

    @GET("v1/search")
    suspend fun search(
        @Query("name") name: String,
        @Query("count") count: Int = 10,
        @Query("language") language: String = "ru",
        @Query("format") format: String = "json"
    ): GeoResponse
}

/** Прогноз погоды Open-Meteo. */
interface ForecastApi {

    @GET("v1/forecast")
    suspend fun getForecast(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("current") current: String,
        @Query("hourly") hourly: String,
        @Query("daily") daily: String,
        @Query("forecast_days") forecastDays: Int = 7,
        @Query("timezone") timezone: String = "auto"
    ): ForecastResponse
}
