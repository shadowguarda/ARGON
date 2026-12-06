package com.argon.launcher.core.theme

import java.util.Calendar

/**
 * Lightweight solar-window helper for ThemeMode.SOLAR without requiring GPS permissions.
 * Uses evening (19:00) to morning (06:30) as default dark window.
 */
object SolarTimes {
    fun isNightNow(calendar: Calendar = Calendar.getInstance()): Boolean {
        val minutes = calendar.get(Calendar.HOUR_OF_DAY) * 60 + calendar.get(Calendar.MINUTE)
        return minutes >= 19 * 60 || minutes < 6 * 60 + 30
    }
}
