package com.weather.app.data.model

/** Город из геокодера Open-Meteo либо сохранённый в настройках. */
data class City(
    val name: String,
    val country: String?,
    val admin1: String?,
    val latitude: Double,
    val longitude: Double
)

// ---------- DTO ответов Open-Meteo (Gson) ----------

data class GeoResponse(val results: List<GeoPlaceDto>? = null)

data class GeoPlaceDto(
    val id: Long? = null,
    val name: String? = null,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val country: String? = null,
    val admin1: String? = null
)

data class ForecastResponse(
    val timezone: String? = null,
    val current: CurrentDto? = null,
    val hourly: HourlyDto? = null,
    val daily: DailyDto? = null
)

data class CurrentDto(
    val time: String? = null,
    val temperature_2m: Double? = null,
    val relative_humidity_2m: Int? = null,
    val apparent_temperature: Double? = null,
    val is_day: Int? = null,
    val weather_code: Int? = null,
    val wind_speed_10m: Double? = null,
    val surface_pressure: Double? = null
)

data class HourlyDto(
    val time: List<String>? = null,
    val temperature_2m: List<Double>? = null,
    val weather_code: List<Int>? = null,
    val precipitation_probability: List<Int>? = null
)

data class DailyDto(
    val time: List<String>? = null,
    val weather_code: List<Int>? = null,
    val temperature_2m_max: List<Double>? = null,
    val temperature_2m_min: List<Double>? = null,
    val precipitation_probability_max: List<Int>? = null
)

fun GeoPlaceDto.toCity(): City = City(
    name = name.orEmpty(),
    country = country,
    admin1 = admin1,
    latitude = latitude ?: 0.0,
    longitude = longitude ?: 0.0
)

// ---------- Модели экрана ----------

enum class WeatherIconType {
    CLEAR_DAY, CLEAR_NIGHT, PARTLY_CLOUDY, CLOUDY, FOG,
    DRIZZLE, RAIN, SNOW, THUNDERSTORM
}

data class CurrentWeather(
    val temperature: Double,
    val feelsLike: Double,
    val humidity: Int,
    val windSpeed: Double,
    val pressure: Double,
    val isDay: Boolean,
    val code: Int,
    val description: String,
    val iconType: WeatherIconType,
    val time: String
)

data class HourlyForecast(
    val time: String,
    val temperature: Double,
    val iconType: WeatherIconType,
    val precipitationProbability: Int
)

data class DailyForecast(
    val date: String,
    val minTemp: Double,
    val maxTemp: Double,
    val iconType: WeatherIconType,
    val precipitationProbability: Int
)

data class WeatherData(
    val timezone: String,
    val current: CurrentWeather,
    val hourly: List<HourlyForecast>,
    val daily: List<DailyForecast>
)

sealed interface WeatherUiState {
    data object Loading : WeatherUiState
    data class Error(val message: String) : WeatherUiState
    data class Success(val data: WeatherData) : WeatherUiState
}
