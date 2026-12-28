package com.weather.app.ui.components

import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AcUnit
import androidx.compose.material.icons.outlined.Cloud
import androidx.compose.material.icons.outlined.Foggy
import androidx.compose.material.icons.outlined.Grain
import androidx.compose.material.icons.outlined.NightsStay
import androidx.compose.material.icons.outlined.PartlyCloudyDay
import androidx.compose.material.icons.outlined.Thunderstorm
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import com.weather.app.data.model.WeatherIconType

private data class WeatherIconStyle(val image: ImageVector, val tint: Color)

private fun WeatherIconType.style(): WeatherIconStyle = when (this) {
    WeatherIconType.CLEAR_DAY -> WeatherIconStyle(Icons.Outlined.WbSunny, Color(0xFFFFB300))
    WeatherIconType.CLEAR_NIGHT -> WeatherIconStyle(Icons.Outlined.NightsStay, Color(0xFF9FA8DA))
    WeatherIconType.PARTLY_CLOUDY -> WeatherIconStyle(Icons.Outlined.PartlyCloudyDay, Color(0xFFFFB300))
    WeatherIconType.CLOUDY -> WeatherIconStyle(Icons.Outlined.Cloud, Color(0xFF90A4AE))
    WeatherIconType.FOG -> WeatherIconStyle(Icons.Outlined.Foggy, Color(0xFF9E9E9E))
    WeatherIconType.DRIZZLE -> WeatherIconStyle(Icons.Outlined.Grain, Color(0xFF4FC3F7))
    WeatherIconType.RAIN -> WeatherIconStyle(Icons.Outlined.WaterDrop, Color(0xFF29B6F6))
    WeatherIconType.SNOW -> WeatherIconStyle(Icons.Outlined.AcUnit, Color(0xFF81D4FA))
    WeatherIconType.THUNDERSTORM -> WeatherIconStyle(Icons.Outlined.Thunderstorm, Color(0xFF9575CD))
}

@Composable
fun WeatherIcon(type: WeatherIconType, size: Dp, modifier: Modifier = Modifier) {
    val style = type.style()
    Icon(
        imageVector = style.image,
        contentDescription = null,
        modifier = modifier.size(size),
        tint = style.tint
    )
}
