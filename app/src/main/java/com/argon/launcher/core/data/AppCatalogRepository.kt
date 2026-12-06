package com.argon.launcher.core.data

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.LauncherActivityInfo
import android.content.pm.LauncherApps
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.drawable.Drawable
import android.net.Uri
import android.os.Build
import android.os.Process
import android.os.UserHandle
import android.os.UserManager
import android.provider.Settings
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.argon.launcher.core.model.DrawerCategory
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.concurrent.ConcurrentHashMap

data class AppEntry(
    val key: String,
    val componentName: ComponentName,
    val userHandle: UserHandle,
    val label: String,
    val packageName: String,
    val installTimeMs: Long,
    val isWorkProfile: Boolean,
    val isPrivateSpace: Boolean,
    val defaultCategoryId: String,
    val dominantHue: Float
)

object AppCategorizer {
    val builtInCategories: List<DrawerCategory> = listOf(
        DrawerCategory("all", "All", "Apps", isBuiltIn = true),
        DrawerCategory("communication", "Communication", "Chat", isBuiltIn = true),
        DrawerCategory("internet", "Internet", "Public", isBuiltIn = true),
        DrawerCategory("social", "Social", "Group", isBuiltIn = true),
        DrawerCategory("media", "Media", "PlayCircle", isBuiltIn = true),
        DrawerCategory("games", "Games", "SportsEsports", isBuiltIn = true),
        DrawerCategory("productivity", "Productivity", "Work", isBuiltIn = true),
        DrawerCategory("finance", "Finance", "AccountBalance", isBuiltIn = true),
        DrawerCategory("shopping", "Shopping", "ShoppingBag", isBuiltIn = true),
        DrawerCategory("utilities", "Utilities", "Build", isBuiltIn = true),
        DrawerCategory("settings", "Settings", "Settings", isBuiltIn = true)
    )

    fun classify(appInfo: ApplicationInfo, label: String): String {
        val pkg = appInfo.packageName.lowercase()
        val lbl = label.lowercase()

        // Explicit package/keyword heuristics for high-accuracy offline classification
        if (pkg.contains("dialer") || pkg.contains("contacts") || pkg.contains("messaging") ||
            pkg.contains("whatsapp") || pkg.contains("telegram") || pkg.contains("signal") ||
            pkg.contains("discord") || pkg.contains("slack") || pkg.contains("gmail") ||
            pkg.contains("mail") || lbl.contains("phone") || lbl.contains("messages")
        ) return "communication"

        if (pkg.contains("chrome") || pkg.contains("browser") || pkg.contains("firefox") ||
            pkg.contains("opera") || pkg.contains("brave") || pkg.contains("duckduckgo") ||
            pkg.contains("edge")
        ) return "internet"

        if (pkg.contains("instagram") || pkg.contains("facebook") || pkg.contains("twitter") ||
            pkg.contains("reddit") || pkg.contains("tiktok") || pkg.contains("snapchat") ||
            pkg.contains("threads") || pkg.contains("mastodon")
        ) return "social"

        if (pkg.contains("bank") || pkg.contains("pay") || pkg.contains("wallet") ||
            pkg.contains("finance") || pkg.contains("upi") || pkg.contains("trading")
        ) return "finance"

        if (pkg.contains("amazon") || pkg.contains("flipkart") || pkg.contains("shop") ||
            pkg.contains("store") || pkg.contains("ebay") || pkg.contains("aliexpress")
        ) return "shopping"

        if (pkg.contains("settings") || pkg.contains("vending") || pkg.contains("updater")) {
            return "settings"
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            return when (appInfo.category) {
                ApplicationInfo.CATEGORY_GAME -> "games"
                ApplicationInfo.CATEGORY_AUDIO,
                ApplicationInfo.CATEGORY_VIDEO,
                ApplicationInfo.CATEGORY_IMAGE -> "media"
                ApplicationInfo.CATEGORY_SOCIAL -> "social"
                ApplicationInfo.CATEGORY_NEWS -> "internet"
                ApplicationInfo.CATEGORY_PRODUCTIVITY -> "productivity"
                ApplicationInfo.CATEGORY_MAPS,
                ApplicationInfo.CATEGORY_ACCESSIBILITY -> "utilities"
                else -> "utilities"
            }
        }
        return "utilities"
    }
}

class AppCatalogRepository(
    private val context: Context,
    private val iconPackManager: IconPackManager
) {
    private val launcherApps = context.getSystemService(Context.LAUNCHER_APPS_SERVICE) as LauncherApps
    private val userManager = context.getSystemService(Context.USER_SERVICE) as UserManager
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val _apps = MutableStateFlow<List<AppEntry>>(emptyList())
    val apps: StateFlow<List<AppEntry>> = _apps.asStateFlow()

    private val iconCache = ConcurrentHashMap<String, ImageBitmap>()

    private val callback = object : LauncherApps.Callback() {
        override fun onPackageRemoved(packageName: String?, user: UserHandle?) = refresh()
        override fun onPackageAdded(packageName: String?, user: UserHandle?) = refresh()
        override fun onPackageChanged(packageName: String?, user: UserHandle?) = refresh()
        override fun onPackagesAvailable(packageNames: Array<out String>?, user: UserHandle?, replacing: Boolean) = refresh()
        override fun onPackagesUnavailable(packageNames: Array<out String>?, user: UserHandle?, replacing: Boolean) = refresh()
    }

    init {
        runCatching { launcherApps.registerCallback(callback) }
        refresh()
    }

    fun refresh() {
        scope.launch {
            val loaded = loadAllApps()
            _apps.value = loaded
        }
    }

    fun clearIconCache() {
        iconCache.clear()
    }

    fun getIconBitmap(entry: AppEntry, sizePx: Int = 144): ImageBitmap? {
        val cacheKey = "${entry.key}@$sizePx"
        iconCache[cacheKey]?.let { return it }

        val drawable = resolveDrawable(entry) ?: return null
        val bitmap = drawableToBitmap(drawable, sizePx)
        val imageBitmap = bitmap.asImageBitmap()
        iconCache[cacheKey] = imageBitmap
        return imageBitmap
    }

    private fun resolveDrawable(entry: AppEntry): Drawable? {
        if (!entry.isWorkProfile && !entry.isPrivateSpace) {
            iconPackManager.getDrawableForComponent(entry.componentName)?.let { return it }
        }
        return runCatching {
            val activityList = launcherApps.getActivityList(entry.packageName, entry.userHandle)
            val info = activityList.firstOrNull { it.componentName == entry.componentName }
            info?.getBadgedIcon(0)
        }.getOrNull() ?: runCatching {
            context.packageManager.getActivityIcon(entry.componentName)
        }.getOrNull()
    }

    private fun loadAllApps(): List<AppEntry> {
        val myUser = Process.myUserHandle()
        val profiles = runCatching { launcherApps.profiles }.getOrElse { listOf(myUser) }
        val pm = context.packageManager
        val result = mutableListOf<AppEntry>()
        val myPackage = context.packageName

        for (profile in profiles) {
            val isMain = profile == myUser
            val isPrivate = !isMain && isPrivateProfile(profile)
            val isWork = !isMain && !isPrivate

            val activities: List<LauncherActivityInfo> = runCatching {
                launcherApps.getActivityList(null, profile)
            }.getOrElse { emptyList() }

            for (info in activities) {
                val component = info.componentName
                if (component.packageName == myPackage) continue

                val label = info.label?.toString()?.takeIf { it.isNotBlank() }
                    ?: component.packageName
                val appInfo = info.applicationInfo
                val installTime = runCatching {
                    pm.getPackageInfo(component.packageName, 0).firstInstallTime
                }.getOrElse { 0L }

                val userSerial = userManager.getSerialNumberForUser(profile)
                val key = "${component.flattenToShortString()}#$userSerial"
                val category = AppCategorizer.classify(appInfo, label)
                val hue = computeDominantHue(info)

                result.add(
                    AppEntry(
                        key = key,
                        componentName = component,
                        userHandle = profile,
                        label = label,
                        packageName = component.packageName,
                        installTimeMs = installTime,
                        isWorkProfile = isWork,
                        isPrivateSpace = isPrivate,
                        defaultCategoryId = category,
                        dominantHue = hue
                    )
                )
            }
        }

        return result.sortedBy { it.label.lowercase() }
    }

    private fun isPrivateProfile(user: UserHandle): Boolean {
        if (Build.VERSION.SDK_INT < 35) return false
        return runCatching {
            val info = launcherApps.getLauncherUserInfo(user)
            info?.userType == UserManager.USER_TYPE_PROFILE_PRIVATE
        }.getOrElse { false }
    }

    private fun computeDominantHue(info: LauncherActivityInfo): Float {
        return runCatching {
            val drawable = info.getIcon(0) ?: return 0f
            val bmp = drawableToBitmap(drawable, 24)
            var rSum = 0L
            var gSum = 0L
            var bSum = 0L
            var count = 0
            for (y in 0 until bmp.height step 2) {
                for (x in 0 until bmp.width step 2) {
                    val px = bmp.getPixel(x, y)
                    val a = Color.alpha(px)
                    if (a > 128) {
                        rSum += Color.red(px)
                        gSum += Color.green(px)
                        bSum += Color.blue(px)
                        count++
                    }
                }
            }
            if (count == 0) return 0f
            val hsv = FloatArray(3)
            Color.RGBToHSV(
                (rSum / count).toInt(),
                (gSum / count).toInt(),
                (bSum / count).toInt(),
                hsv
            )
            hsv[0]
        }.getOrElse { 0f }
    }

    private fun drawableToBitmap(drawable: Drawable, sizePx: Int): Bitmap {
        val bmp = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        drawable.setBounds(0, 0, sizePx, sizePx)
        drawable.draw(canvas)
        return bmp
    }

    fun launchApp(entry: AppEntry): Boolean {
        return runCatching {
            launcherApps.startMainActivity(entry.componentName, entry.userHandle, null, null)
            true
        }.getOrElse {
            runCatching {
                val intent = Intent(Intent.ACTION_MAIN).apply {
                    addCategory(Intent.CATEGORY_LAUNCHER)
                    component = entry.componentName
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
                }
                context.startActivity(intent)
                true
            }.getOrElse { false }
        }
    }

    fun openAppInfo(entry: AppEntry) {
        runCatching {
            launcherApps.startAppDetailsActivity(entry.componentName, entry.userHandle, null, null)
        }.onFailure {
            val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.fromParts("package", entry.packageName, null)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }
    }

    fun requestUninstall(entry: AppEntry) {
        val intent = Intent(Intent.ACTION_DELETE).apply {
            data = Uri.fromParts("package", entry.packageName, null)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }
}
