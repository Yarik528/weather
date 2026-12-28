package com.weather.app.data

import com.weather.app.data.api.ForecastApi
import com.weather.app.data.api.GeoApi
import com.weather.app.data.model.City
import com.weather.app.data.model.CurrentWeather
import com.weather.app.data.model.DailyForecast
import com.weather.app.data.model.ForecastResponse
import com.weather.app.data.model.GeoResponse
import com.weather.app.data.model.HourlyForecast
import com.weather.app.data.model.WeatherCodeMapper
import com.weather.app.data.model.WeatherData
import com.weather.app.data.model.toCity
import java.time.LocalDateTime

class WeatherRepository(
    private val geoApi: GeoApi,
    private val forecastApi: ForecastApi
) {

    suspend fun searchCities(query: String): List<City> {
        val response: GeoResponse = geoApi.search(name = query)
        return response.results?.map { it.toCity() } ?: emptyList()
    }

    suspend fun getWeather(latitude: Double, longitude: Double): WeatherData {
        val response = forecastApi.getForecast(
            latitude = latitude,
            longitude = longitude,
            current = "temperature_2m,relative_humidity_2m,apparent_temperature,is_day,weather_code,wind_speed_10m,surface_pressure",
            hourly = "temperature_2m,weather_code,precipitation_probability",
            daily = "weather_code,temperature_2m_max,temperature_2m_min,precipitation_probability_max"
        )
        return response.toWeatherData()
    }
}

private fun ForecastResponse.toWeatherData(): WeatherData {
    val current = checkNotNull(current) { "Нет данных о текущей погоде" }
    val isDay = (current.is_day ?: 1) == 1
    val code = current.weather_code ?: 0
    val currentWeather = CurrentWeather(
        temperature = current.temperature_2m ?: 0.0,
        feelsLike = current.apparent_temperature ?: 0.0,
        humidity = current.relative_humidity_2m ?: 0,
        windSpeed = current.wind_speed_10m ?: 0.0,
        pressure = current.surface_pressure ?: 0.0,
        isDay = isDay,
        code = code,
        description = WeatherCodeMapper.description(code),
        iconType = WeatherCodeMapper.iconType(code, isDay),
        time = current.time.orEmpty()
    )

    // 24 часа, начиная с текущего часа
    val from = LocalDateTime.now().minusHours(1)
    val hourlyTimes = hourly?.time.orEmpty()
    val hourlyTemps = hourly?.temperature_2m.orEmpty()
    val hourlyCodes = hourly?.weather_code.orEmpty()
    val hourlyPrecip = hourly?.precipitation_probability.orEmpty()
    val hourlyList = buildList {
        for (index in hourlyTimes.indices) {
            val time = runCatching { LocalDateTime.parse(hourlyTimes[index]) }.getOrNull() ?: continue
            if (time.isBefore(from)) continue
            add(
                HourlyForecast(
                    time = hourlyTimes[index],
                    temperature = hourlyTemps.getOrElse(index) { 0.0 },
                    iconType = WeatherCodeMapper.iconType(hourlyCodes.getOrElse(index) { 0 }, true),
                    precipitationProbability = hourlyPrecip.getOrElse(index) { 0 }
                )
            )
            if (size == 24) break
        }
    }

    val dailyTimes = daily?.time.orEmpty()
    val dailyCodes = daily?.weather_code.orEmpty()
    val dailyMax = daily?.temperature_2m_max.orEmpty()
    val dailyMin = daily?.temperature_2m_min.orEmpty()
    val dailyPrecip = daily?.precipitation_probability_max.orEmpty()
    val dailyList = dailyTimes.mapIndexed { index, date ->
        DailyForecast(
            date = date,
            minTemp = dailyMin.getOrElse(index) { 0.0 },
            maxTemp = dailyMax.getOrElse(index) { 0.0 },
            iconType = WeatherCodeMapper.iconType(dailyCodes.getOrElse(index) { 0 }, true),
            precipitationProbability = dailyPrecip.getOrElse(index) { 0 }
        )
    }

    return WeatherData(
        timezone = timezone.orEmpty(),
        current = currentWeather,
        hourly = hourlyList,
        daily = dailyList
    )
}
