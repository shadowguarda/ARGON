package com.argon.launcher.service

import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class ArgonNotificationListener : NotificationListenerService() {

    companion object {
        private val _packageCounts = MutableStateFlow<Map<String, Int>>(emptyMap())
        val packageCounts: StateFlow<Map<String, Int>> = _packageCounts.asStateFlow()

        @Volatile
        private var instance: ArgonNotificationListener? = null

        fun isConnected(): Boolean = instance != null
    }

    override fun onListenerConnected() {
        super.onListenerConnected()
        instance = this
        recomputeCounts()
    }

    override fun onListenerDisconnected() {
        if (instance === this) instance = null
        _packageCounts.value = emptyMap()
        super.onListenerDisconnected()
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        recomputeCounts()
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification?) {
        recomputeCounts()
    }

    private fun recomputeCounts() {
        val active = runCatching { activeNotifications }.getOrNull() ?: return
        val counts = mutableMapOf<String, Int>()
        for (sbn in active) {
            if (sbn.isOngoing) continue
            counts[sbn.packageName] = (counts[sbn.packageName] ?: 0) + 1
        }
        _packageCounts.value = counts
    }
}
