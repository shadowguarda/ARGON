package com.argon.launcher.integrations.terminal

import android.content.Context
import android.content.Intent

data class TerminalAppInfo(
    val packageName: String,
    val label: String
)

/**
 * Modular, honest integration for installed Android terminal emulators
 * (e.g., Termux, ConnectBot) without bundling unverified native rootfs images.
 */
object TerminalBridge {

    private val knownTerminals = listOf(
        "com.termux" to "Termux",
        "org.connectbot" to "ConnectBot",
        "com.sonelli.juicessh" to "JuiceSSH"
    )

    fun findInstalledTerminals(context: Context): List<TerminalAppInfo> {
        val pm = context.packageManager
        return knownTerminals.mapNotNull { (pkg, name) ->
            val launch = pm.getLaunchIntentForPackage(pkg)
            if (launch != null) TerminalAppInfo(pkg, name) else null
        }
    }

    fun launchTerminal(context: Context, packageName: String): Boolean {
        val intent = context.packageManager.getLaunchIntentForPackage(packageName)
            ?.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            ?: return false
        return runCatching {
            context.startActivity(intent)
            true
        }.getOrElse { false }
    }
}
