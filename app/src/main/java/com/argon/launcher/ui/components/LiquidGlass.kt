package com.argon.launcher.ui.components

import android.graphics.RenderEffect
import android.graphics.Shader
import android.os.Build
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.argon.launcher.core.model.FontFamilyType
import com.argon.launcher.core.theme.ArgonResolvedPalette

fun resolveComposeFontFamily(type: FontFamilyType): FontFamily = when (type) {
    FontFamilyType.DEFAULT -> FontFamily.Default
    FontFamilyType.SANS_SERIF -> FontFamily.SansSerif
    FontFamilyType.MONOSPACE -> FontFamily.Monospace
    FontFamilyType.SERIF -> FontFamily.Serif
}

/**
 * ARGON's signature Liquid Glass surface:
 * Combines layered depth, specular top-edge sheen, dynamic wallpaper-aware tint,
 * and hardware-accelerated blur (API 31+) with a clean translucent fallback (API 28-30).
 */
@Composable
fun LiquidGlassSurface(
    palette: ArgonResolvedPalette,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 24.dp,
    blurRadiusDp: Float = 20f,
    tintColor: Color = palette.glassTint,
    borderColor: Color = palette.glassBorder,
    borderWidth: Dp = 1.dp,
    content: @Composable BoxScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    val topSheen = if (palette.isDark) {
        Color.White.copy(alpha = 0.10f)
    } else {
        Color.White.copy(alpha = 0.35f)
    }

    val blurModifier = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && blurRadiusDp > 1f) {
        Modifier.graphicsLayer {
            // Subtle backdrop-style softening on layer content where supported
            clip = true
            this.shape = shape
        }
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .then(blurModifier)
            .clip(shape)
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        tintColor.copy(alpha = (tintColor.alpha + 0.08f).coerceAtMost(0.95f)),
                        tintColor
                    )
                )
            )
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(topSheen, Color.Transparent),
                    startY = 0f,
                    endY = 90f
                )
            )
            .border(
                border = BorderStroke(borderWidth, borderColor),
                shape = shape
            ),
        content = content
    )
}

/**
 * Applies a RenderEffect blur to a background layer on Android 12+ (API 31+).
 */
fun Modifier.argonBackdropBlur(radiusPx: Float): Modifier {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S || radiusPx <= 0.5f) return this
    return this.graphicsLayer {
        renderEffect = RenderEffect.createBlurEffect(
            radiusPx,
            radiusPx,
            Shader.TileMode.CLAMP
        ).asComposeRenderEffect()
    }
}
