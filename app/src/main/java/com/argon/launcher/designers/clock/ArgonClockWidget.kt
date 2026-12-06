package com.argon.launcher.designers.clock

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.argon.launcher.core.model.ClockConfig
import com.argon.launcher.core.model.ClockStyleType
import com.argon.launcher.core.theme.ArgonResolvedPalette
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun ArgonClockWidget(
    clock: ClockConfig,
    palette: ArgonResolvedPalette,
    fontFamily: FontFamily,
    modifier: Modifier = Modifier
) {
    if (!clock.enabled) return

    val context = LocalContext.current
    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }

    LaunchedEffect(clock.showSeconds, clock.style) {
        val interval = if (clock.showSeconds || clock.style == ClockStyleType.BINARY || clock.style == ClockStyleType.ORBIT) {
            1000L
        } else {
            15000L
        }
        while (true) {
            nowMs = System.currentTimeMillis()
            delay(interval)
        }
    }

    val cal = remember(nowMs) { Calendar.getInstance().apply { timeInMillis = nowMs } }
    val battery = remember(nowMs / 30000L) { readBatteryStatus(context) }

    val timePattern = when {
        clock.use24Hour && clock.showSeconds -> "HH:mm:ss"
        clock.use24Hour -> "HH:mm"
        clock.showSeconds -> "h:mm:ss a"
        else -> "h:mm a"
    }
    val timeText = remember(nowMs, timePattern) {
        SimpleDateFormat(timePattern, Locale.getDefault()).format(Date(nowMs))
    }
    val dateText = remember(nowMs / 60000L) {
        SimpleDateFormat("EEE, MMM d", Locale.getDefault()).format(Date(nowMs))
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        when (clock.style) {
            ClockStyleType.DIGITAL -> {
                Text(
                    text = timeText,
                    color = palette.textPrimary,
                    fontSize = (42f * clock.sizeScale).sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = fontFamily
                )
            }
            ClockStyleType.MINIMAL -> {
                Text(
                    text = timeText,
                    color = palette.textPrimary,
                    fontSize = (32f * clock.sizeScale).sp,
                    fontWeight = FontWeight.Light,
                    fontFamily = fontFamily
                )
            }
            ClockStyleType.BINARY -> {
                BinaryClockView(
                    hour = cal.get(Calendar.HOUR_OF_DAY),
                    minute = cal.get(Calendar.MINUTE),
                    second = cal.get(Calendar.SECOND),
                    palette = palette
                )
            }
            ClockStyleType.ORBIT -> {
                OrbitClockView(
                    hour = cal.get(Calendar.HOUR),
                    minute = cal.get(Calendar.MINUTE),
                    second = cal.get(Calendar.SECOND),
                    timeText = timeText,
                    palette = palette,
                    fontFamily = fontFamily
                )
            }
            ClockStyleType.ANALOG -> {
                AnalogClockView(
                    hour = cal.get(Calendar.HOUR),
                    minute = cal.get(Calendar.MINUTE),
                    second = cal.get(Calendar.SECOND),
                    showSeconds = clock.showSeconds,
                    palette = palette
                )
            }
        }

        if (clock.showDate || clock.showBattery) {
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                if (clock.showDate) {
                    Text(
                        text = dateText,
                        color = palette.textSecondary,
                        fontSize = 13.sp,
                        fontFamily = fontFamily,
                        fontWeight = FontWeight.Medium
                    )
                }
                if (clock.showDate && clock.showBattery) {
                    Text(
                        text = "  •  ",
                        color = palette.textSecondary.copy(alpha = 0.6f),
                        fontSize = 13.sp
                    )
                }
                if (clock.showBattery) {
                    Icon(
                        imageVector = if (battery.charging) Icons.Rounded.BatteryChargingFull else Icons.Rounded.BatteryStd,
                        contentDescription = "Battery",
                        tint = if (battery.charging) palette.accent else palette.textSecondary,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = "${battery.percent}%",
                        color = palette.textSecondary,
                        fontSize = 13.sp,
                        fontFamily = fontFamily,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

@Composable
private fun BinaryClockView(
    hour: Int,
    minute: Int,
    second: Int,
    palette: ArgonResolvedPalette
) {
    val columns = listOf(hour / 10, hour % 10, minute / 10, minute % 10, second / 10, second % 10)
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(vertical = 4.dp)
    ) {
        columns.forEach { digit ->
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                for (bit in 3 downTo 0) {
                    val on = ((digit shr bit) and 1) == 1
                    Box(
                        modifier = Modifier
                            .size(9.dp)
                            .clip(CircleShape)
                            .background(
                                if (on) palette.accent
                                else palette.textSecondary.copy(alpha = 0.22f)
                            )
                    )
                }
            }
        }
    }
}

@Composable
private fun OrbitClockView(
    hour: Int,
    minute: Int,
    second: Int,
    timeText: String,
    palette: ArgonResolvedPalette,
    fontFamily: FontFamily
) {
    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(116.dp)) {
        Canvas(modifier = Modifier.size(112.dp)) {
            val stroke = 4.dp.toPx()
            drawArc(
                color = palette.textSecondary.copy(alpha = 0.18f),
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                style = Stroke(stroke)
            )
            drawArc(
                color = palette.accent,
                startAngle = -90f,
                sweepAngle = ((hour % 12) + minute / 60f) / 12f * 360f,
                useCenter = false,
                style = Stroke(stroke, cap = StrokeCap.Round)
            )
            val mInset = 10.dp.toPx()
            drawArc(
                color = palette.textPrimary.copy(alpha = 0.75f),
                startAngle = -90f,
                sweepAngle = (minute / 60f) * 360f,
                useCenter = false,
                topLeft = Offset(mInset, mInset),
                size = androidx.compose.ui.geometry.Size(size.width - mInset * 2, size.height - mInset * 2),
                style = Stroke(stroke * 0.8f, cap = StrokeCap.Round)
            )
            val sInset = 20.dp.toPx()
            drawArc(
                color = palette.accent.copy(alpha = 0.55f),
                startAngle = -90f,
                sweepAngle = (second / 60f) * 360f,
                useCenter = false,
                topLeft = Offset(sInset, sInset),
                size = androidx.compose.ui.geometry.Size(size.width - sInset * 2, size.height - sInset * 2),
                style = Stroke(stroke * 0.6f, cap = StrokeCap.Round)
            )
        }
        Text(
            text = timeText,
            color = palette.textPrimary,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = fontFamily
        )
    }
}

@Composable
private fun AnalogClockView(
    hour: Int,
    minute: Int,
    second: Int,
    showSeconds: Boolean,
    palette: ArgonResolvedPalette
) {
    Canvas(modifier = Modifier.size(104.dp)) {
        val c = Offset(size.width / 2f, size.height / 2f)
        val r = minOf(size.width, size.height) / 2f - 4.dp.toPx()
        drawCircle(
            color = palette.glassBorder,
            radius = r,
            center = c,
            style = Stroke(2.dp.toPx())
        )
        for (i in 0 until 12) {
            val angle = Math.toRadians((i * 30 - 90).toDouble())
            val start = Offset(
                (c.x + (r - 6.dp.toPx()) * cos(angle)).toFloat(),
                (c.y + (r - 6.dp.toPx()) * sin(angle)).toFloat()
            )
            val end = Offset(
                (c.x + r * cos(angle)).toFloat(),
                (c.y + r * sin(angle)).toFloat()
            )
            drawLine(palette.textSecondary.copy(alpha = 0.6f), start, end, strokeWidth = 1.5.dp.toPx())
        }

        val hAngle = Math.toRadians(((hour % 12 + minute / 60f) * 30f - 90f).toDouble())
        drawLine(
            color = palette.textPrimary,
            start = c,
            end = Offset((c.x + r * 0.52f * cos(hAngle)).toFloat(), (c.y + r * 0.52f * sin(hAngle)).toFloat()),
            strokeWidth = 3.5.dp.toPx(),
            cap = StrokeCap.Round
        )

        val mAngle = Math.toRadians((minute * 6f - 90f).toDouble())
        drawLine(
            color = palette.textPrimary,
            start = c,
            end = Offset((c.x + r * 0.74f * cos(mAngle)).toFloat(), (c.y + r * 0.74f * sin(mAngle)).toFloat()),
            strokeWidth = 2.5.dp.toPx(),
            cap = StrokeCap.Round
        )

        if (showSeconds) {
            val sAngle = Math.toRadians((second * 6f - 90f).toDouble())
            drawLine(
                color = palette.accent,
                start = c,
                end = Offset((c.x + r * 0.82f * cos(sAngle)).toFloat(), (c.y + r * 0.82f * sin(sAngle)).toFloat()),
                strokeWidth = 1.5.dp.toPx(),
                cap = StrokeCap.Round
            )
        }
        drawCircle(color = palette.accent, radius = 3.dp.toPx(), center = c)
    }
}

private data class BatteryInfo(val percent: Int, val charging: Boolean)

private fun readBatteryStatus(context: Context): BatteryInfo {
    val intent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
    val level = intent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
    val scale = intent?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
    val status = intent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
    val pct = if (level >= 0 && scale > 0) (level * 100) / scale else 100
    val charging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
        status == BatteryManager.BATTERY_STATUS_FULL
    return BatteryInfo(pct, charging)
}
