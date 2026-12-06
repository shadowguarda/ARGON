package com.argon.launcher.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.argon.launcher.core.model.IconGlassMode
import com.argon.launcher.core.model.IconShapeType
import com.argon.launcher.core.theme.ArgonResolvedPalette
import kotlin.math.cos
import kotlin.math.sin

private const val SQUIRCLE_HANDLE = 0.92f

fun resolveIconShape(shapeType: IconShapeType, cornerRadiusDp: Float): Shape = when (shapeType) {
    IconShapeType.CIRCLE -> CircleShape
    IconShapeType.SQUARE -> RectangleShape
    IconShapeType.CROP -> RoundedCornerShape((cornerRadiusDp * 0.35f).dp)
    IconShapeType.ROUNDED_SQUARE,
    IconShapeType.SYSTEM -> RoundedCornerShape(cornerRadiusDp.dp)
    IconShapeType.SQUIRCLE -> GenericShape { size, _ ->
        val s = minOf(size.width, size.height)
        val c = s * 0.5f
        val r = s * 0.5f
        val k = r * SQUIRCLE_HANDLE
        moveTo(c, c - r)
        cubicTo(c + k, c - r, c + r, c - k, c + r, c)
        cubicTo(c + r, c + k, c + k, c + r, c, c + r)
        cubicTo(c - k, c + r, c - r, c + k, c - r, c)
        cubicTo(c - r, c - k, c - k, c - r, c, c - r)
        close()
    }
    IconShapeType.TEARDROP -> RoundedCornerShape(
        topStartPercent = 50,
        topEndPercent = 50,
        bottomStartPercent = 50,
        bottomEndPercent = 12
    )
    IconShapeType.PEBBLE -> GenericShape { size, _ ->
        val s = minOf(size.width, size.height)
        val r = s * 0.5f
        moveTo(s * 0.53f, 0f)
        cubicTo(s * 0.53f + r * 0.62f, 0f, s, s * 0.47f - r * 0.62f, s, s * 0.47f)
        cubicTo(s, s * 0.47f + r * 0.68f, s * 0.47f + r * 0.68f, s, s * 0.47f, s)
        cubicTo(s * 0.47f - r * 0.62f, s, 0f, s * 0.53f + r * 0.62f, 0f, s * 0.53f)
        cubicTo(0f, s * 0.53f - r * 0.68f, s * 0.53f - r * 0.68f, 0f, s * 0.53f, 0f)
        close()
    }
    IconShapeType.VESSEL -> GenericShape { size, _ ->
        val s = minOf(size.width, size.height)
        moveTo(s * 0.5f, 0f)
        cubicTo(s * 0.88f, 0f, s, s * 0.2f, s, s * 0.6f)
        cubicTo(s, s * 0.88f, s * 0.82f, s, s * 0.5f, s)
        cubicTo(s * 0.18f, s, 0f, s * 0.88f, 0f, s * 0.6f)
        cubicTo(0f, s * 0.2f, s * 0.12f, 0f, s * 0.5f, 0f)
        close()
    }
    IconShapeType.FLOWER -> GenericShape { size, _ ->
        val cx = size.width * 0.5f
        val cy = size.height * 0.5f
        val r = minOf(cx, cy)
        val petals = 4
        val step = (Math.PI * 2.0) / petals
        moveTo(cx + r * 0.72f, cy)
        for (i in 0 until petals) {
            val a1 = i * step + step * 0.5
            val a2 = (i + 1) * step
            quadraticTo(
                (cx + r * 1.12f * cos(a1)).toFloat(),
                (cy + r * 1.12f * sin(a1)).toFloat(),
                (cx + r * 0.72f * cos(a2)).toFloat(),
                (cy + r * 0.72f * sin(a2)).toFloat()
            )
        }
        close()
    }
    IconShapeType.PLATFORM -> RoundedCornerShape(
        topStartPercent = 28,
        topEndPercent = 28,
        bottomStartPercent = 14,
        bottomEndPercent = 14
    )
    IconShapeType.HEXAGON -> regularPolygonShape(6, -30.0)
    IconShapeType.HEXAGON_ROUNDED -> regularPolygonShape(6, 0.0)
    IconShapeType.PENTAGON -> regularPolygonShape(5, -90.0)
    IconShapeType.HEPTAGON -> regularPolygonShape(7, -90.0)
    IconShapeType.OCTAGON -> regularPolygonShape(8, -67.5)
}

private fun regularPolygonShape(sides: Int, startDeg: Double): Shape = GenericShape { size, _ ->
    val cx = size.width / 2f
    val cy = size.height / 2f
    val r = minOf(cx, cy)
    for (i in 0 until sides) {
        val angle = Math.toRadians(startDeg + (360.0 / sides) * i)
        val x = (cx + r * cos(angle)).toFloat()
        val y = (cy + r * sin(angle)).toFloat()
        if (i == 0) moveTo(x, y) else lineTo(x, y)
    }
    close()
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ArgonAppIcon(
    label: String,
    bitmap: ImageBitmap?,
    palette: ArgonResolvedPalette,
    iconSize: Dp,
    iconShape: IconShapeType,
    iconCornerRadiusDp: Float,
    showLabel: Boolean,
    fontFamily: FontFamily,
    fontScale: Float,
    badgeCount: Int = 0,
    iconGlass: IconGlassMode = IconGlassMode.OFF,
    tileFramed: Boolean = false,
    tileBorderWidthDp: Float = 1f,
    cornerScale: Float = 1f,
    onClick: () -> Unit,
    onLongClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.90f else 1f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 500f),
        label = "iconPressScale"
    )
    val shape = remember(iconShape, iconCornerRadiusDp) {
        resolveIconShape(iconShape, iconCornerRadiusDp)
    }
    val tileShape = remember(cornerScale) {
        if (cornerScale <= 0.02f) RectangleShape
        else RoundedCornerShape((16f * cornerScale).dp)
    }

    val containerModifier = if (tileFramed) {
        modifier
            .clip(tileShape)
            .background(palette.glassTint)
            .border(tileBorderWidthDp.dp, palette.tileBorder, tileShape)
            .padding(horizontal = 4.dp, vertical = 6.dp)
    } else {
        modifier.padding(2.dp)
    }

    Column(
        modifier = containerModifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .combinedClickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
                onLongClick = onLongClick
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(contentAlignment = Alignment.TopEnd) {
            Box(
                modifier = Modifier
                    .size(iconSize)
                    .clip(shape)
                    .background(palette.glassTint.copy(alpha = 0.22f))
                    .then(
                        when (iconGlass) {
                            IconGlassMode.OFF -> Modifier.border(
                                0.5.dp,
                                palette.glassBorder.copy(alpha = 0.30f),
                                shape
                            )
                            IconGlassMode.FROSTED -> Modifier
                                .background(
                                    Brush.verticalGradient(
                                        listOf(
                                            Color.White.copy(alpha = 0.30f),
                                            palette.glassTint.copy(alpha = 0.55f),
                                            Color.White.copy(alpha = 0.10f)
                                        )
                                    )
                                )
                                .border(1.dp, Color.White.copy(alpha = 0.70f), shape)
                            IconGlassMode.CLEAR -> Modifier
                                .background(
                                    Brush.verticalGradient(
                                        listOf(
                                            Color.White.copy(alpha = 0.30f),
                                            Color.White.copy(alpha = 0.09f),
                                            Color.White.copy(alpha = 0.12f)
                                        )
                                    )
                                )
                                .border(1.dp, Color.White.copy(alpha = 0.90f), shape)
                            IconGlassMode.SMOKED -> Modifier
                                .background(
                                    Brush.verticalGradient(
                                        listOf(
                                            Color(0xFF0C0E16).copy(alpha = 0.50f),
                                            Color(0xFF0C0E16).copy(alpha = 0.65f)
                                        )
                                    )
                                )
                                .border(1.dp, Color.White.copy(alpha = 0.38f), shape)
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (bitmap != null) {
                    Image(
                        bitmap = bitmap,
                        contentDescription = label,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(if (iconGlass != IconGlassMode.OFF) 3.dp else 0.dp)
                            .clip(shape)
                    )
                } else {
                    Text(
                        text = label.take(1).uppercase(),
                        color = palette.textPrimary,
                        fontWeight = FontWeight.Bold,
                        fontFamily = fontFamily,
                        fontSize = (18 * fontScale).sp
                    )
                }
            }

            if (badgeCount > 0) {
                Box(
                    modifier = Modifier
                        .offset(x = 3.dp, y = (-3).dp)
                        .size(if (badgeCount > 9) 18.dp else 15.dp)
                        .clip(CircleShape)
                        .background(palette.accent)
                        .border(1.dp, palette.surfaceBackground, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (badgeCount > 99) "+" else badgeCount.toString(),
                        color = Color.White,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        if (showLabel) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = label,
                color = palette.textPrimary,
                fontSize = (11.5f * fontScale).sp,
                fontFamily = fontFamily,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ArgonFolderIcon(
    name: String,
    previewBitmaps: List<ImageBitmap?>,
    palette: ArgonResolvedPalette,
    iconSize: Dp,
    iconCornerRadiusDp: Float,
    showLabel: Boolean,
    fontFamily: FontFamily,
    fontScale: Float,
    badgeCount: Int = 0,
    onClick: () -> Unit,
    onLongClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
            .padding(2.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(contentAlignment = Alignment.TopEnd) {
            LiquidGlassSurface(
                palette = palette,
                cornerRadius = iconCornerRadiusDp.dp,
                modifier = Modifier.size(iconSize)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    for (row in 0 until 2) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally)
                        ) {
                            for (col in 0 until 2) {
                                val idx = row * 2 + col
                                val bmp = previewBitmaps.getOrNull(idx)
                                Box(
                                    modifier = Modifier
                                        .size((iconSize - 18.dp) / 2f)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(Color.White.copy(alpha = 0.08f))
                                ) {
                                    if (bmp != null) {
                                        Image(
                                            bitmap = bmp,
                                            contentDescription = null,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (badgeCount > 0) {
                Box(
                    modifier = Modifier
                        .offset(x = 3.dp, y = (-3).dp)
                        .size(16.dp)
                        .clip(CircleShape)
                        .background(palette.accent)
                        .border(1.dp, palette.surfaceBackground, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (badgeCount > 99) "+" else badgeCount.toString(),
                        color = Color.White,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        if (showLabel) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = name,
                color = palette.textPrimary,
                fontSize = (11.5f * fontScale).sp,
                fontFamily = fontFamily,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}
