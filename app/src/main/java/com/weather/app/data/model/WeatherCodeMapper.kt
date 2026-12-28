package com.weather.app.data.model

/**
 * Маппинг WMO-кодов погоды Open-Meteo
 * (https://open-meteo.com/en/docs → Weather Variable) в описания на русском и типы иконок.
 */
object WeatherCodeMapper {

    fun description(code: Int): String = when (code) {
        0 -> "Ясно"
        1 -> "Преимущественно ясно"
        2 -> "Переменная облачность"
        3 -> "Пасмурно"
        45 -> "Туман"
        48 -> "Изморозь"
        51 -> "Слабая морось"
        53 -> "Морось"
        55 -> "Сильная морось"
        56, 57 -> "Замерзающая морось"
        61 -> "Слабый дождь"
        63 -> "Дождь"
        65 -> "Сильный дождь"
        66, 67 -> "Замерзающий дождь"
        71 -> "Слабый снег"
        73 -> "Снег"
        75 -> "Сильный снег"
        77 -> "Снежные зёрна"
        80 -> "Слабый ливень"
        81 -> "Ливень"
        82 -> "Сильный ливень"
        85 -> "Снегопад"
        86 -> "Сильный снегопад"
        95 -> "Гроза"
        96 -> "Гроза с градом"
        99 -> "Сильная гроза с градом"
        else -> "Переменная облачность"
    }

    fun iconType(code: Int, isDay: Boolean): WeatherIconType = when (code) {
        0 -> if (isDay) WeatherIconType.CLEAR_DAY else WeatherIconType.CLEAR_NIGHT
        1, 2 -> WeatherIconType.PARTLY_CLOUDY
        3 -> WeatherIconType.CLOUDY
        45, 48 -> WeatherIconType.FOG
        51, 53, 55, 56, 57 -> WeatherIconType.DRIZZLE
        61, 63, 65, 66, 67, 80, 81, 82 -> WeatherIconType.RAIN
        71, 73, 75, 77, 85, 86 -> WeatherIconType.SNOW
        95, 96, 99 -> WeatherIconType.THUNDERSTORM
        else -> WeatherIconType.CLOUDY
    }
}
