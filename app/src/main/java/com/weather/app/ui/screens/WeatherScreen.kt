package com.weather.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Air
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.Compress
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Umbrella
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.weather.app.data.model.City
import com.weather.app.data.model.CurrentWeather
import com.weather.app.data.model.DailyForecast
import com.weather.app.data.model.HourlyForecast
import com.weather.app.data.model.WeatherData
import com.weather.app.data.model.WeatherUiState
import com.weather.app.ui.AppViewModel
import com.weather.app.ui.components.GlassBackdrop
import com.weather.app.ui.components.GlassIconButton
import com.weather.app.ui.components.GlassTextButton
import com.weather.app.ui.components.LiquidGlassCard
import com.weather.app.ui.components.LocalGlassBackdrop
import com.weather.app.ui.components.WeatherIcon
import com.weather.app.ui.components.drawSkyScene
import com.weather.app.ui.components.glassPalette
import com.weather.app.util.Formatters

/**
 * Главный экран. Фон — «небо» (градиент + мягкие световые пятна),
 * все карточки — жидкое стекло: размытый RenderEffect.createBlurEffect()
 * снимок фона под карточкой + тинт + блик + рамка.
 * Контент прокручивается под стеклянной шапкой.
 */
@Composable
fun WeatherScreen(viewModel: AppViewModel, onOpenSearch: () -> Unit) {
    val uiState by viewModel.uiState.collectAsState()
    val city by viewModel.city.collectAsState()
    val palette = glassPalette()

    val rootSize = remember { mutableStateOf(IntSize.Zero) }
    val backdrop = remember(palette) {
        GlassBackdrop { offset -> drawSkyScene(palette, rootSize.value, offset) }
    }

    // Отступ сверху для контента: высота шапки + статус-бар
    val contentTopPadding =
        WindowInsets.statusBars.asPaddingValues().calculateTopPadding() + 96.dp

    Box(
        modifier = Modifier
            .fillMaxSize()
            .onSizeChanged { rootSize.value = it }
    ) {
        // Фон: та же сцена, что рисуется под стеклом карточек
        Spacer(
            modifier = Modifier
                .fillMaxSize()
                .drawBehind { drawSkyScene(palette, rootSize.value, Offset.Zero) }
        )

        CompositionLocalProvider(LocalGlassBackdrop provides backdrop) {
            when (val state = uiState) {
                is WeatherUiState.Loading -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(top = contentTopPadding),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = Color.White)
                    }
                }
                is WeatherUiState.Error -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(top = contentTopPadding),
                        contentAlignment = Alignment.Center
                    ) {
                        ErrorContent(
                            message = state.message,
                            onRetry = { viewModel.refresh() }
                        )
                    }
                }
                is WeatherUiState.Success -> {
                    WeatherContent(
                        data = state.data,
                        contentTopPadding = contentTopPadding,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            WeatherHeader(
                city = city,
                onOpenSearch = onOpenSearch,
                onRefresh = { viewModel.refresh() },
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
            )
        }
    }
}

@Composable
private fun WeatherHeader(
    city: City,
    onOpenSearch: () -> Unit,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        LiquidGlassCard(
            modifier = Modifier.weight(1f, fill = false),
            shape = RoundedCornerShape(20.dp)
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Text(
                    text = city.name,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (!city.country.isNullOrEmpty()) {
                    Text(
                        text = city.country.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.72f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
        GlassIconButton(
            icon = Icons.Outlined.Search,
            contentDescription = "Поиск города",
            onClick = onOpenSearch
        )
        GlassIconButton(
            icon = Icons.Outlined.Refresh,
            contentDescription = "Обновить",
            onClick = onRefresh
        )
    }
}

@Composable
private fun WeatherContent(
    data: WeatherData,
    contentTopPadding: Dp,
    modifier: Modifier = Modifier
) {
    val bottomPadding =
        WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() + 24.dp

    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = contentTopPadding,
            bottom = bottomPadding
        ),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item { CurrentWeatherHeader(current = data.current) }
        item { CurrentDetails(data = data) }
        item { SectionTitle("Почасовой прогноз") }
        item { HourlyForecastRow(hours = data.hourly) }
        item { SectionTitle("Прогноз на 7 дней") }
        items(data.daily, key = { it.date }) { day ->
            DailyForecastCard(day = day)
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold,
        color = Color.White.copy(alpha = 0.92f)
    )
}

@Composable
private fun CurrentWeatherHeader(current: CurrentWeather, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(8.dp))
        WeatherIcon(type = current.iconType, size = 96.dp)
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = Formatters.temperature(current.temperature),
            style = MaterialTheme.typography.displayMedium,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
        Text(
            text = current.description,
            style = MaterialTheme.typography.titleLarge,
            color = Color.White
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Ощущается как ${Formatters.temperature(current.feelsLike)}",
            style = MaterialTheme.typography.bodyLarge,
            color = Color.White.copy(alpha = 0.74f)
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = "Обновлено: ${Formatters.formatDateTime(current.time)}",
            style = MaterialTheme.typography.labelSmall,
            color = Color.White.copy(alpha = 0.52f)
        )
    }
}

@Composable
private fun CurrentDetails(data: WeatherData) {
    val todayPrecip = data.daily.firstOrNull()?.precipitationProbability ?: 0
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            DetailCard(
                modifier = Modifier.weight(1f),
                title = "Влажность",
                value = Formatters.percent(data.current.humidity),
                icon = Icons.Outlined.WaterDrop
            )
            DetailCard(
                modifier = Modifier.weight(1f),
                title = "Ветер",
                value = Formatters.wind(data.current.windSpeed),
                icon = Icons.Outlined.Air
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            DetailCard(
                modifier = Modifier.weight(1f),
                title = "Давление",
                value = Formatters.pressure(data.current.pressure),
                icon = Icons.Outlined.Compress
            )
            DetailCard(
                modifier = Modifier.weight(1f),
                title = "Осадки сегодня",
                value = Formatters.percent(todayPrecip),
                icon = Icons.Outlined.Umbrella
            )
        }
    }
}

@Composable
private fun DetailCard(
    title: String,
    value: String,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    val palette = glassPalette()
    LiquidGlassCard(modifier = modifier) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                    tint = palette.accent
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White.copy(alpha = 0.74f)
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall,
                color = Color.White
            )
        }
    }
}

@Composable
private fun HourlyForecastRow(hours: List<HourlyForecast>) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(hours) { hour ->
            val palette = glassPalette()
            // Мелкие чипы без размытия фона — экономим GPU
            LiquidGlassCard(frosted = false, shape = RoundedCornerShape(18.dp)) {
                Column(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = Formatters.formatHour(hour.time),
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White.copy(alpha = 0.74f)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    WeatherIcon(type = hour.iconType, size = 28.dp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = Formatters.temperature(hour.temperature),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White
                    )
                    if (hour.precipitationProbability > 0) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Outlined.WaterDrop,
                                contentDescription = null,
                                modifier = Modifier.size(12.dp),
                                tint = palette.accent
                            )
                            Spacer(modifier = Modifier.width(2.dp))
                            Text(
                                text = "${hour.precipitationProbability}%",
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.accent
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DailyForecastCard(day: DailyForecast) {
    val palette = glassPalette()
    LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            WeatherIcon(type = day.iconType, size = 32.dp)
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = Formatters.formatDay(day.date),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White
                )
                if (day.precipitationProbability > 0) {
                    Text(
                        text = "Осадки: ${day.precipitationProbability}%",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.accent
                    )
                }
            }
            Text(
                text = "${Formatters.temperature(day.minTemp)} / ${Formatters.temperature(day.maxTemp)}",
                style = MaterialTheme.typography.titleSmall,
                color = Color.White.copy(alpha = 0.85f)
            )
        }
    }
}

@Composable
private fun ErrorContent(message: String, onRetry: () -> Unit) {
    LiquidGlassCard(shape = RoundedCornerShape(28.dp)) {
        Column(
            modifier = Modifier.padding(horizontal = 28.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Outlined.CloudOff,
                contentDescription = null,
                modifier = Modifier.size(52.dp),
                tint = Color.White.copy(alpha = 0.75f)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Не удалось загрузить погоду",
                style = MaterialTheme.typography.titleMedium,
                color = Color.White,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.74f),
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(20.dp))
            GlassTextButton(text = "Повторить", onClick = onRetry)
        }
    }
}
