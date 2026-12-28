package com.weather.app.ui.components

import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AcUnit
import androidx.compose.material.icons.outlined.BlurOn
import androidx.compose.material.icons.outlined.Cloud
import androidx.compose.material.icons.outlined.Grain
import androidx.compose.material.icons.outlined.NightsStay
import androidx.compose.material.icons.outlined.Thunderstorm
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.group
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.weather.app.data.model.WeatherIconType

private data class WeatherIconStyle(val image: ImageVector, val tint: Color)

/**
 * Свои вектор «переменная облачность»: солнце выглядывает из-за облака.
 * Глифы partly_cloudy_day/foggy существуют только в Material Symbols,
 * а в классическом наборе androidx.material.icons их нет — поэтому рисуем сами.
 */
private val PartlyCloudyIcon: ImageVector = ImageVector.Builder(
    name = "PartlyCloudy",
    defaultWidth = 24.dp,
    defaultHeight = 24.dp,
    viewportWidth = 24f,
    viewportHeight = 24f
).apply {
    // Солнце: круг
    path(
        fill = SolidColor(Color(0xFF000000)),
        pathBuilder = {
            moveTo(10.8f, 7.5f)
            arcTo(2.8f, 2.8f, 0f, true, true, 5.2f, 7.5f)
            arcTo(2.8f, 2.8f, 0f, true, true, 10.8f, 7.5f)
            close()
        }
    )
    // Солнце: лучи
    path(
        stroke = SolidColor(Color(0xFF000000)),
        strokeLineWidth = 1.6f,
        strokeLineCap = StrokeCap.Round,
        pathBuilder = {
            moveTo(8f, 2.2f); lineTo(8f, 3.7f)
            moveTo(5.1f, 4.6f); lineTo(4f, 3.5f)
            moveTo(2.5f, 7.5f); lineTo(4f, 7.5f)
            moveTo(5.1f, 10.4f); lineTo(4f, 11.5f)
            moveTo(8f, 11.3f); lineTo(8f, 12.8f)
        }
    )
    // Облако: контур классической иконки cloud, масштаб 0.54, сдвиг вправо-вниз
    group(scaleX = 0.54f, scaleY = 0.54f, translationX = 9.6f, translationY = 7.4f) {
        path(
            fill = SolidColor(Color(0xFF000000)),
            pathBuilder = {
                moveTo(19.35f, 10.04f)
                curveTo(18.67f, 6.59f, 15.64f, 4f, 12f, 4f)
                curveTo(9.11f, 4f, 6.6f, 5.64f, 5.53f, 8.06f)
                curveTo(2.34f, 8.36f, 0f, 10.91f, 0f, 14f)
                curveToRelative(0f, 3.87f, 3.13f, 7f, 7f, 7f)
                horizontalToRelative(13f)
                curveToRelative(2.76f, 0f, 5f, -2.24f, 5f, -5f)
                curveToRelative(0f, -2.64f, -1.85f, -4.88f, -4.28f, -5.35f)
                close()
            }
        )
    }
}.build()

private fun WeatherIconType.style(): WeatherIconStyle = when (this) {
    WeatherIconType.CLEAR_DAY -> WeatherIconStyle(Icons.Outlined.WbSunny, Color(0xFFFFB300))
    WeatherIconType.CLEAR_NIGHT -> WeatherIconStyle(Icons.Outlined.NightsStay, Color(0xFF9FA8DA))
    WeatherIconType.PARTLY_CLOUDY -> WeatherIconStyle(PartlyCloudyIcon, Color(0xFFFFB300))
    WeatherIconType.CLOUDY -> WeatherIconStyle(Icons.Outlined.Cloud, Color(0xFF90A4AE))
    WeatherIconType.FOG -> WeatherIconStyle(Icons.Outlined.BlurOn, Color(0xFF9E9E9E))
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
