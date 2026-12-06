package com.argon.launcher.core.data

import android.appwidget.AppWidgetHost
import android.appwidget.AppWidgetHostView
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProviderInfo
import android.content.Context
import android.os.Build
import android.os.Bundle
import android.util.SizeF

/**
 * Manages standard Android AppWidgetHost lifecycle, binding, and view creation.
 */
class WidgetHostManager(private val context: Context) {

    companion object {
        const val HOST_ID = 0x4152474E // "ARGN"
    }

    val appWidgetManager: AppWidgetManager = AppWidgetManager.getInstance(context)
    val appWidgetHost: AppWidgetHost = AppWidgetHost(context, HOST_ID)

    fun startListening() {
        runCatching { appWidgetHost.startListening() }
    }

    fun stopListening() {
        runCatching { appWidgetHost.stopListening() }
    }

    fun allocateAppWidgetId(): Int = appWidgetHost.allocateAppWidgetId()

    fun deleteAppWidgetId(appWidgetId: Int) {
        runCatching { appWidgetHost.deleteAppWidgetId(appWidgetId) }
    }

    fun getInstalledProviders(): List<AppWidgetProviderInfo> {
        return appWidgetManager.installedProviders
            .sortedBy { it.loadLabel(context.packageManager).lowercase() }
    }

    fun getProviderInfo(appWidgetId: Int): AppWidgetProviderInfo? {
        return appWidgetManager.getAppWidgetInfo(appWidgetId)
    }

    fun bindAppWidgetIdIfAllowed(appWidgetId: Int, provider: AppWidgetProviderInfo): Boolean {
        return appWidgetManager.bindAppWidgetIdIfAllowed(appWidgetId, provider.provider)
    }

    fun createWidgetView(
        activityContext: Context,
        appWidgetId: Int,
        widthDp: Int,
        heightDp: Int
    ): AppWidgetHostView? {
        val info = getProviderInfo(appWidgetId) ?: return null
        val view = appWidgetHost.createView(activityContext, appWidgetId, info)
        view.setAppWidget(appWidgetId, info)
        updateWidgetSize(view, widthDp, heightDp)
        return view
    }

    fun updateWidgetSize(view: AppWidgetHostView, widthDp: Int, heightDp: Int) {
        val options = Bundle().apply {
            putInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, widthDp)
            putInt(AppWidgetManager.OPTION_APPWIDGET_MAX_WIDTH, widthDp)
            putInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, heightDp)
            putInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, heightDp)
        }
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                view.updateAppWidgetSize(options, listOf(SizeF(widthDp.toFloat(), heightDp.toFloat())))
            } else {
                @Suppress("DEPRECATION")
                view.updateAppWidgetSize(options, widthDp, heightDp, widthDp, heightDp)
            }
        }
    }
}
