package com.argon.launcher.core.data

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.Resources
import android.graphics.drawable.Drawable
import android.util.Xml
import org.xmlpull.v1.XmlPullParser
import java.io.InputStream

data class IconPackInfo(
    val packageName: String,
    val label: String
)

/**
 * Discovers ADW / Nova / Smart Launcher icon packs and resolves ComponentName icons
 * via appfilter.xml (from both res/xml and assets/).
 */
class IconPackManager(private val context: Context) {

    private var activePackPackage: String? = null
    private var packResources: Resources? = null
    private val componentToDrawable = mutableMapOf<String, String>()
    private val drawableCache = mutableMapOf<String, Drawable?>()

    fun getInstalledIconPacks(): List<IconPackInfo> {
        val pm = context.packageManager
        val actions = listOf(
            "org.adw.launcher.THEMES",
            "com.novalauncher.THEME",
            "com.anddoes.launcher.THEME",
            "com.gau.go.launcherex.theme"
        )
        val found = linkedMapOf<String, IconPackInfo>()
        for (action in actions) {
            val resolved = pm.queryIntentActivities(Intent(action), PackageManager.GET_META_DATA)
            for (info in resolved) {
                val pkg = info.activityInfo?.packageName ?: continue
                if (!found.containsKey(pkg)) {
                    val label = info.loadLabel(pm)?.toString() ?: pkg
                    found[pkg] = IconPackInfo(pkg, label)
                }
            }
        }
        return found.values.sortedBy { it.label.lowercase() }
    }

    @Synchronized
    fun loadIconPack(packageName: String?) {
        if (packageName == activePackPackage) return
        activePackPackage = packageName
        componentToDrawable.clear()
        drawableCache.clear()
        packResources = null

        if (packageName.isNullOrBlank()) return

        try {
            val res = context.packageManager.getResourcesForApplication(packageName)
            packResources = res

            val xmlId = res.getIdentifier("appfilter", "xml", packageName)
            if (xmlId != 0) {
                parseAppFilterXml(res.getXml(xmlId))
                return
            }

            runCatching {
                res.assets.open("appfilter.xml").use { stream ->
                    parseAppFilterStream(stream)
                }
            }
        } catch (_: Exception) {
            activePackPackage = null
            packResources = null
        }
    }

    @Synchronized
    fun getDrawableForComponent(componentName: ComponentName): Drawable? {
        val pkg = activePackPackage ?: return null
        val res = packResources ?: return null

        val key = "ComponentInfo{${componentName.packageName}/${componentName.className}}"
        val drawableName = componentToDrawable[key]
            ?: componentToDrawable[componentName.packageName]
            ?: return null

        if (drawableCache.containsKey(drawableName)) {
            return drawableCache[drawableName]
        }

        val resId = res.getIdentifier(drawableName, "drawable", pkg)
        val drawable = if (resId != 0) {
            runCatching { res.getDrawable(resId, null) }.getOrNull()
        } else null

        drawableCache[drawableName] = drawable
        return drawable
    }

    private fun parseAppFilterStream(stream: InputStream) {
        val parser = Xml.newPullParser()
        parser.setInput(stream, "UTF-8")
        parseAppFilterXml(parser)
    }

    private fun parseAppFilterXml(parser: XmlPullParser) {
        var eventType = parser.eventType
        while (eventType != XmlPullParser.END_DOCUMENT) {
            if (eventType == XmlPullParser.START_TAG && parser.name == "item") {
                val component = parser.getAttributeValue(null, "component")
                val drawable = parser.getAttributeValue(null, "drawable")
                if (!component.isNullOrBlank() && !drawable.isNullOrBlank()) {
                    componentToDrawable[component] = drawable
                }
            }
            eventType = parser.next()
        }
    }
}
