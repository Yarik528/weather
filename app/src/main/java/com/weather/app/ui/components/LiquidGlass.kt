package com.weather.app.ui.components

import android.graphics.RenderEffect
import android.graphics.Shader
import android.os.Build
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp

/**
 * Система «жидкого стекла» (liquid glass):
 *  - фон-небо с мягкими световыми пятнами рисуется один раз на весь экран;
 *  - каждая стеклянная карточка рисует ТА ЖЕ сцену фона, смещённую на свою
 *    позицию, и размывает её через RenderEffect.createBlurEffect() (API 31+),
 *    поэтому под стеклом видно размытое «то, что действительно сзади»;
 *  - сверху добавляются полупрозрачный тинт, диагональный блик и тонкая
 *    светлая рамка — классический вид frosted glass.
 * На Android 10–11 (API 29–30) RenderEffect недоступен: остаётся тинт,
 * блик и рамка — приложение не падает, просто стекло без размытия.
 */

/** Палитра неба и стекла для светлой/тёмной темы. */
data class GlassPalette(
    val skyTop: Color,
    val skyMid: Color,
    val skyBottom: Color,
    val warmBlob: Color,
    val coolBlob: Color,
    val glassTintTop: Color,
    val glassTintBottom: Color,
    val glassBorder: Color,
    val accent: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textTertiary: Color
)

val LightGlassPalette = GlassPalette(
    skyTop = Color(0xFF59A7F0),
    skyMid = Color(0xFF3D82D8),
    skyBottom = Color(0xFF2C5CB8),
    warmBlob = Color(0xFFFFD489).copy(alpha = 0.50f),
    coolBlob = Color(0xFF9ADCFF).copy(alpha = 0.40f),
    glassTintTop = Color.White.copy(alpha = 0.26f),
    glassTintBottom = Color.White.copy(alpha = 0.10f),
    glassBorder = Color.White.copy(alpha = 0.45f),
    accent = Color(0xFFFFE7A8),
    textPrimary = Color.White,
    textSecondary = Color.White.copy(alpha = 0.74f),
    textTertiary = Color.White.copy(alpha = 0.52f)
)

val DarkGlassPalette = GlassPalette(
    skyTop = Color(0xFF1D2C50),
    skyMid = Color(0xFF141F3B),
    skyBottom = Color(0xFF0A1226),
    warmBlob = Color(0xFFE8A24B).copy(alpha = 0.28f),
    coolBlob = Color(0xFF5288C8).copy(alpha = 0.30f),
    glassTintTop = Color.White.copy(alpha = 0.14f),
    glassTintBottom = Color.White.copy(alpha = 0.06f),
    glassBorder = Color.White.copy(alpha = 0.26f),
    accent = Color(0xFFA6CFFF),
    textPrimary = Color.White,
    textSecondary = Color.White.copy(alpha = 0.72f),
    textTertiary = Color.White.copy(alpha = 0.50f)
)

@Composable
fun glassPalette(): GlassPalette =
    if (isSystemInDarkTheme()) DarkGlassPalette else LightGlassPalette

/**
 * Описание сцены фона. Экран рисует её как фон, а каждая стеклянная
 * карточка — как размытую «подложку» со смещением на свою позицию.
 */
class GlassBackdrop(val draw: DrawScope.(contentOffset: Offset) -> Unit)

val LocalGlassBackdrop = staticCompositionLocalOf<GlassBackdrop?> { null }

/**
 * Рисует сцену неба: вертикальный градиент + три мягких световых пятна.
 * [contentOffset] — позиция карточки относительно корня: сцена рисуется
 * со сдвигом -offset, поэтому под стеклом оказывается ровно тот участок
 * неба, который за карточкой и находится.
 */
fun DrawScope.drawSkyScene(palette: GlassPalette, rootSize: IntSize, contentOffset: Offset) {
    val w = rootSize.width.coerceAtLeast(1).toFloat()
    val h = rootSize.height.coerceAtLeast(1).toFloat()
    translate(-contentOffset.x, -contentOffset.y) {
        drawRect(
            brush = Brush.verticalGradient(
                0f to palette.skyTop,
                0.55f to palette.skyMid,
                1f to palette.skyBottom,
                startY = 0f,
                endY = h
            ),
            topLeft = Offset.Zero,
            size = Size(w, h)
        )
        // тёплое «солнечное» свечение сверху справа
        drawCircle(
            brush = Brush.radialGradient(
                0f to palette.warmBlob,
                1f to Color.Transparent,
                center = Offset(w * 0.82f, h * 0.06f),
                radius = w * 0.6f
            ),
            center = Offset(w * 0.82f, h * 0.06f),
            radius = w * 0.6f
        )
        // холодное свечение слева
        drawCircle(
            brush = Brush.radialGradient(
                0f to palette.coolBlob,
                1f to Color.Transparent,
                center = Offset(w * 0.02f, h * 0.45f),
                radius = w * 0.7f
            ),
            center = Offset(w * 0.02f, h * 0.45f),
            radius = w * 0.7f
        )
        // мягкий отсвет снизу справа
        drawCircle(
            brush = Brush.radialGradient(
                0f to palette.warmBlob.copy(alpha = palette.warmBlob.alpha * 0.55f),
                1f to Color.Transparent,
                center = Offset(w * 0.90f, h * 0.82f),
                radius = w * 0.5f
            ),
            center = Offset(w * 0.90f, h * 0.82f),
            radius = w * 0.5f
        )
    }
}

/**
 * Стеклянная карточка. Размытие фона через RenderEffect.createBlurEffect()
 * включается на API 31+, если задан [frosted] и вокруг есть GlassBackdrop.
 */
@Composable
fun LiquidGlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(24.dp),
    blurRadius: Dp = 24.dp,
    frosted: Boolean = true,
    content: @Composable BoxScope.() -> Unit
) {
    val palette = glassPalette()
    val backdrop = LocalGlassBackdrop.current
    val density = LocalDensity.current
    val blurPx = with(density) { blurRadius.toPx() }

    val blurEffect = if (frosted && backdrop != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        remember(blurPx) {
            RenderEffect.createBlurEffect(blurPx, blurPx, Shader.TileMode.CLAMP)
                .asComposeRenderEffect()
        }
    } else {
        null
    }

    // Позиция карточки: пишется в состояние, читается в фазе отрисовки,
    // поэтому прокрутка не вызывает рекомпозицию — только перерисовку.
    val position = remember { mutableStateOf(Offset.Zero) }

    Box(
        modifier = modifier
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    listOf(
                        palette.glassBorder,
                        palette.glassBorder.copy(alpha = palette.glassBorder.alpha * 0.35f)
                    )
                ),
                shape = shape
            )
            .clip(shape)
            .onGloballyPositioned { position.value = it.positionInRoot() }
    ) {
        if (backdrop != null && blurEffect != null) {
            Spacer(
                modifier = Modifier
                    .matchParentSize()
                    .graphicsLayer { renderEffect = blurEffect }
                    // draw — это DrawScope.(Offset) -> Unit: при вызове через точку
                    // неявный DrawScope не подставляется, поэтому явный invoke(this, ...)
                    .drawBehind { backdrop.draw.invoke(this, position.value) }
            )
        }
        Spacer(
            modifier = Modifier
                .matchParentSize()
                .drawBehind {
                    // базовый тинт стекла
                    drawRect(
                        brush = Brush.verticalGradient(
                            listOf(palette.glassTintTop, palette.glassTintBottom)
                        )
                    )
                    // диагональный блик
                    drawRect(
                        brush = Brush.linearGradient(
                            0f to Color.White.copy(alpha = 0.20f),
                            0.45f to Color.Transparent,
                            start = Offset.Zero,
                            end = Offset(size.width * 0.6f, size.height)
                        )
                    )
                }
        )
        content()
    }
}

/** Круглая стеклянная кнопка-иконка (без размытия фона — слишком мала). */
@Composable
fun GlassIconButton(
    icon: ImageVector,
    contentDescription: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = glassPalette()
    Box(
        modifier = modifier
            .size(42.dp)
            .border(1.dp, palette.glassBorder, CircleShape)
            .clip(CircleShape)
            .drawBehind {
                drawRect(
                    brush = Brush.verticalGradient(
                        listOf(palette.glassTintTop, palette.glassTintBottom)
                    )
                )
                drawRect(
                    brush = Brush.linearGradient(
                        0f to Color.White.copy(alpha = 0.25f),
                        0.5f to Color.Transparent,
                        start = Offset.Zero,
                        end = Offset(size.width, size.height)
                    )
                )
            }
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = Color.White,
            modifier = Modifier.size(22.dp)
        )
    }
}

/** Стеклянная «таблетка»-кнопка с текстом. */
@Composable
fun GlassTextButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = glassPalette()
    Box(
        modifier = modifier
            .border(1.dp, palette.glassBorder, RoundedCornerShape(50))
            .clip(RoundedCornerShape(50))
            .drawBehind {
                drawRect(
                    brush = Brush.verticalGradient(
                        listOf(
                            palette.glassTintTop.copy(alpha = palette.glassTintTop.alpha * 1.4f),
                            palette.glassTintBottom
                        )
                    )
                )
            }
            .clickable(onClick = onClick)
            .padding(horizontal = 24.dp, vertical = 10.dp)
    ) {
        Text(
            text = text,
            color = Color.White,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold
        )
    }
}
