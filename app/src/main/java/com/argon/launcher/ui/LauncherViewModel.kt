package com.argon.launcher.ui

import android.appwidget.AppWidgetProviderInfo
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.argon.launcher.AppGraph
import com.argon.launcher.core.data.AppEntry
import com.argon.launcher.core.data.IconPackInfo
import com.argon.launcher.core.model.ArgonConfig
import com.argon.launcher.core.model.ArgonTheme
import com.argon.launcher.core.model.ClockConfig
import com.argon.launcher.core.model.DockConfig
import com.argon.launcher.core.model.DrawerCategory
import com.argon.launcher.core.model.DrawerConfig
import com.argon.launcher.core.model.DrawerFolder
import com.argon.launcher.core.model.GestureActionType
import com.argon.launcher.core.model.GestureConfig
import com.argon.launcher.core.model.HomeConfig
import com.argon.launcher.core.model.HomeItem
import com.argon.launcher.core.model.HomePage
import com.argon.launcher.core.model.HomeProfile
import com.argon.launcher.core.search.SearchCandidate
import com.argon.launcher.core.search.SearchResultItem
import com.argon.launcher.core.theme.ArgonResolvedPalette
import com.argon.launcher.core.theme.ArgonThemeEngine
import com.argon.launcher.service.ArgonAccessibilityService
import com.argon.launcher.service.ArgonNotificationListener
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

data class LauncherUiState(
    val config: ArgonConfig = ArgonConfig(),
    val apps: List<AppEntry> = emptyList(),
    val appByKey: Map<String, AppEntry> = emptyMap(),
    val badges: Map<String, Int> = emptyMap(),
    val iconPacks: List<IconPackInfo> = emptyList(),
    val isDrawerOpen: Boolean = false,
    val isStudioOpen: Boolean = false,
    val isSearchFocused: Boolean = false,
    val openFolderId: String? = null,
    val editingWidgetId: String? = null
)

class LauncherViewModel(private val graph: AppGraph) : ViewModel() {

    private val isDrawerOpen = MutableStateFlow(false)
    private val isStudioOpen = MutableStateFlow(false)
    private val isSearchFocused = MutableStateFlow(false)
    private val openFolderId = MutableStateFlow<String?>(null)
    private val editingWidgetId = MutableStateFlow<String?>(null)
    private val iconPacks = MutableStateFlow<List<IconPackInfo>>(emptyList())

    val uiState: StateFlow<LauncherUiState> = combine(
        graph.configRepository.config,
        graph.appCatalog.apps,
        ArgonNotificationListener.packageCounts,
        iconPacks,
        combine(
            isDrawerOpen,
            isStudioOpen,
            isSearchFocused,
            openFolderId,
            editingWidgetId
        ) { drawer, studio, search, folder, widget ->
            UiOverlayState(drawer, studio, search, folder, widget)
        }
    ) { config, apps, badges, packs, overlays ->
        graph.iconPackManager.loadIconPack(config.selectedIconPack)
        LauncherUiState(
            config = config,
            apps = apps,
            appByKey = apps.associateBy { it.key },
            badges = badges,
            iconPacks = packs,
            isDrawerOpen = overlays.drawerOpen,
            isStudioOpen = overlays.studioOpen,
            isSearchFocused = overlays.searchFocused,
            openFolderId = overlays.openFolderId,
            editingWidgetId = overlays.editingWidgetId
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = LauncherUiState()
    )

    init {
        iconPacks.value = graph.iconPackManager.getInstalledIconPacks()
        viewModelScope.launch {
            combine(graph.configRepository.config, graph.appCatalog.apps) { cfg, apps ->
                cfg to apps
            }.collect { (cfg, apps) ->
                if (!cfg.homeSeeded && apps.isNotEmpty()) {
                    seedInitialLayout(apps)
                }
            }
        }
    }

    private suspend fun seedInitialLayout(apps: List<AppEntry>) {
        val dockApps = apps.take(5).mapIndexed { idx, app ->
            HomeItem.AppShortcut(
                id = "dock_${app.key}",
                componentKey = app.key,
                col = idx,
                row = 0
            )
        }
        val homeApps = apps.drop(5).take(8).mapIndexed { idx, app ->
            HomeItem.AppShortcut(
                id = "home_${app.key}",
                componentKey = app.key,
                col = idx % 4,
                row = idx / 4
            )
        }
        graph.configRepository.update { cfg ->
            if (cfg.homeSeeded) cfg
            else cfg.copy(
                homeSeeded = true,
                dockItems = dockApps,
                homePages = listOf(HomePage(id = "page_0", items = homeApps))
            )
        }
    }

    fun resolvePalette(context: Context, theme: ArgonTheme): ArgonResolvedPalette {
        return ArgonThemeEngine.resolvePalette(context, theme)
    }

    fun openDrawer(focusSearch: Boolean = false) {
        isStudioOpen.value = false
        openFolderId.value = null
        isSearchFocused.value = focusSearch
        isDrawerOpen.value = true
    }

    fun closeDrawer() {
        isDrawerOpen.value = false
        isSearchFocused.value = false
    }

    fun openStudio() {
        isDrawerOpen.value = false
        openFolderId.value = null
        isStudioOpen.value = true
    }

    fun closeStudio() {
        isStudioOpen.value = false
    }

    fun openFolder(folderId: String?) {
        openFolderId.value = folderId
    }

    fun setEditingWidget(widgetItemId: String?) {
        editingWidgetId.value = widgetItemId
    }

    fun launchApp(entry: AppEntry) {
        if (graph.appCatalog.launchApp(entry)) {
            val now = System.currentTimeMillis()
            graph.configRepository.updateAsync { cfg ->
                val count = (cfg.appUsageCounts[entry.key] ?: 0) + 1
                cfg.copy(
                    appUsageCounts = cfg.appUsageCounts + (entry.key to count),
                    appLastUsed = cfg.appLastUsed + (entry.key to now)
                )
            }
            closeDrawer()
            openFolderId.value = null
        }
    }

    fun search(query: String): List<SearchResultItem> {
        val state = uiState.value
        val results = mutableListOf<SearchResultItem>()
        graph.searchEngine.evaluateMath(query)?.let { results.add(it) }

        val candidates = state.apps
            .filter { it.key !in state.config.hiddenApps }
            .map { app ->
                SearchCandidate(
                    key = app.key,
                    label = state.config.customAppLabels[app.key] ?: app.label,
                    packageName = app.packageName,
                    usageCount = state.config.appUsageCounts[app.key] ?: 0
                )
            }
        results.addAll(graph.searchEngine.searchApps(query, candidates))
        return results
    }

    fun executeGesture(context: Context, action: GestureActionType) {
        when (action) {
            GestureActionType.NONE -> Unit
            GestureActionType.OPEN_DRAWER -> openDrawer(focusSearch = false)
            GestureActionType.OPEN_SEARCH -> openDrawer(focusSearch = true)
            GestureActionType.EXPAND_NOTIFICATIONS -> {
                if (!ArgonAccessibilityService.performNotifications()) {
                    expandStatusBarFallback(context, "expandNotificationsPanel")
                }
            }
            GestureActionType.OPEN_QUICK_SETTINGS -> {
                if (!ArgonAccessibilityService.performQuickSettings()) {
                    expandStatusBarFallback(context, "expandSettingsPanel")
                }
            }
            GestureActionType.LOCK_SCREEN -> {
                if (!ArgonAccessibilityService.performLockScreen()) {
                    context.startActivity(
                        Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
                            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    )
                }
            }
            GestureActionType.OPEN_RECENTS -> ArgonAccessibilityService.performRecents()
            GestureActionType.OPEN_STUDIO -> openStudio()
            GestureActionType.TOGGLE_DOCK -> updateDock { it.copy(enabled = !it.enabled) }
        }
    }

    private fun expandStatusBarFallback(context: Context, methodName: String) {
        runCatching {
            val sbService = context.getSystemService("statusbar") ?: return
            val sbClass = Class.forName("android.app.StatusBarManager")
            sbClass.getMethod(methodName).invoke(sbService)
        }
    }

    fun openWebSearch(context: Context, query: String) {
        val encoded = Uri.encode(query)
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/search?q=$encoded"))
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        runCatching { context.startActivity(intent) }
    }

    fun pinAppToHome(appKey: String, pageIndex: Int = 0) {
        graph.configRepository.updateAsync { cfg ->
            val pages = cfg.homePages.toMutableList()
            val targetIdx = pageIndex.coerceIn(0, pages.lastIndex.coerceAtLeast(0))
            val page = pages.getOrNull(targetIdx) ?: HomePage("page_0")
            val occupied = page.items.flatMap { item ->
                (item.col until item.col + item.colSpan).flatMap { c ->
                    (item.row until item.row + item.rowSpan).map { r -> c to r }
                }
            }.toSet()

            var freePos: Pair<Int, Int>? = null
            outer@ for (r in 0 until cfg.home.rows) {
                for (c in 0 until cfg.home.columns) {
                    if ((c to r) !in occupied) {
                        freePos = c to r
                        break@outer
                    }
                }
            }
            val (col, row) = freePos ?: (0 to 0)
            val newItem = HomeItem.AppShortcut(
                id = "app_${UUID.randomUUID()}",
                componentKey = appKey,
                col = col,
                row = row
            )
            pages[targetIdx] = page.copy(items = page.items + newItem)
            cfg.copy(homePages = pages)
        }
    }

    fun pinAppToDock(appKey: String) {
        graph.configRepository.updateAsync { cfg ->
            if (cfg.dockItems.size >= cfg.dock.slots) return@updateAsync cfg
            val newItem = HomeItem.AppShortcut(
                id = "dock_${UUID.randomUUID()}",
                componentKey = appKey,
                col = cfg.dockItems.size,
                row = 0
            )
            cfg.copy(dockItems = cfg.dockItems + newItem)
        }
    }

    fun removeDockItem(itemId: String) {
        graph.configRepository.updateAsync { cfg ->
            cfg.copy(dockItems = cfg.dockItems.filterNot { it.id == itemId })
        }
    }

    fun addWidgetToHome(
        appWidgetId: Int,
        provider: AppWidgetProviderInfo,
        pageIndex: Int = 0
    ) {
        graph.configRepository.updateAsync { cfg ->
            val pages = cfg.homePages.toMutableList()
            val targetIdx = pageIndex.coerceIn(0, pages.lastIndex.coerceAtLeast(0))
            val page = pages[targetIdx]
            val widget = HomeItem.WidgetItem(
                id = "widget_${UUID.randomUUID()}",
                appWidgetId = appWidgetId,
                providerPackage = provider.provider.packageName,
                providerClass = provider.provider.className,
                col = 0,
                row = 0,
                colSpan = 2.coerceAtMost(cfg.home.columns),
                rowSpan = 2.coerceAtMost(cfg.home.rows)
            )
            pages[targetIdx] = page.copy(items = page.items + widget)
            cfg.copy(homePages = pages)
        }
    }

    fun moveHomeItem(pageIndex: Int, itemId: String, newCol: Int, newRow: Int) {
        graph.configRepository.updateAsync { cfg ->
            if (cfg.home.lockLayout) return@updateAsync cfg
            val pages = cfg.homePages.toMutableList()
            val page = pages.getOrNull(pageIndex) ?: return@updateAsync cfg
            val updatedItems = page.items.map { item ->
                if (item.id != itemId) item
                else {
                    val c = newCol.coerceIn(0, (cfg.home.columns - item.colSpan).coerceAtLeast(0))
                    val r = newRow.coerceIn(0, (cfg.home.rows - item.rowSpan).coerceAtLeast(0))
                    when (item) {
                        is HomeItem.AppShortcut -> item.copy(col = c, row = r)
                        is HomeItem.WidgetItem -> item.copy(col = c, row = r)
                        is HomeItem.FolderItem -> item.copy(col = c, row = r)
                    }
                }
            }
            pages[pageIndex] = page.copy(items = updatedItems)
            cfg.copy(homePages = pages)
        }
    }

    fun resizeWidget(pageIndex: Int, widgetId: String, newColSpan: Int, newRowSpan: Int) {
        graph.configRepository.updateAsync { cfg ->
            val pages = cfg.homePages.toMutableList()
            val page = pages.getOrNull(pageIndex) ?: return@updateAsync cfg
            val updatedItems = page.items.map { item ->
                if (item is HomeItem.WidgetItem && item.id == widgetId) {
                    item.copy(
                        colSpan = newColSpan.coerceIn(1, (cfg.home.columns - item.col).coerceAtLeast(1)),
                        rowSpan = newRowSpan.coerceIn(1, (cfg.home.rows - item.row).coerceAtLeast(1))
                    )
                } else item
            }
            pages[pageIndex] = page.copy(items = updatedItems)
            cfg.copy(homePages = pages)
        }
    }

    fun createFolderFromItems(pageIndex: Int, sourceId: String, targetId: String) {
        graph.configRepository.updateAsync { cfg ->
            val pages = cfg.homePages.toMutableList()
            val page = pages.getOrNull(pageIndex) ?: return@updateAsync cfg
            val source = page.items.find { it.id == sourceId } as? HomeItem.AppShortcut ?: return@updateAsync cfg
            val target = page.items.find { it.id == targetId } ?: return@updateAsync cfg

            val remaining = page.items.filterNot { it.id == sourceId || it.id == targetId }
            val mergedFolder = when (target) {
                is HomeItem.AppShortcut -> HomeItem.FolderItem(
                    id = "folder_${UUID.randomUUID()}",
                    name = "Folder",
                    componentKeys = listOf(target.componentKey, source.componentKey),
                    col = target.col,
                    row = target.row
                )
                is HomeItem.FolderItem -> target.copy(
                    componentKeys = (target.componentKeys + source.componentKey).distinct()
                )
                else -> return@updateAsync cfg
            }
            pages[pageIndex] = page.copy(items = remaining + mergedFolder)
            cfg.copy(homePages = pages)
        }
    }

    fun renameFolder(pageIndex: Int, folderId: String, newName: String) {
        graph.configRepository.updateAsync { cfg ->
            val pages = cfg.homePages.toMutableList()
            val page = pages.getOrNull(pageIndex) ?: return@updateAsync cfg
            val updated = page.items.map { item ->
                if (item is HomeItem.FolderItem && item.id == folderId) item.copy(name = newName) else item
            }
            pages[pageIndex] = page.copy(items = updated)
            cfg.copy(homePages = pages)
        }
    }

    fun removeAppFromFolder(pageIndex: Int, folderId: String, appKey: String) {
        graph.configRepository.updateAsync { cfg ->
            val pages = cfg.homePages.toMutableList()
            val page = pages.getOrNull(pageIndex) ?: return@updateAsync cfg
            val updated = page.items.mapNotNull { item ->
                if (item is HomeItem.FolderItem && item.id == folderId) {
                    val keys = item.componentKeys.filterNot { it == appKey }
                    when {
                        keys.isEmpty() -> null
                        keys.size == 1 -> HomeItem.AppShortcut(
                            id = "app_${UUID.randomUUID()}",
                            componentKey = keys.first(),
                            col = item.col,
                            row = item.row
                        )
                        else -> item.copy(componentKeys = keys)
                    }
                } else item
            }
            pages[pageIndex] = page.copy(items = updated)
            cfg.copy(homePages = pages)
        }
    }

    fun removeHomeItem(pageIndex: Int, itemId: String) {
        graph.configRepository.updateAsync { cfg ->
            val pages = cfg.homePages.toMutableList()
            val page = pages.getOrNull(pageIndex) ?: return@updateAsync cfg
            val removed = page.items.find { it.id == itemId }
            if (removed is HomeItem.WidgetItem) {
                graph.widgetHost.deleteAppWidgetId(removed.appWidgetId)
            }
            pages[pageIndex] = page.copy(items = page.items.filterNot { it.id == itemId })
            cfg.copy(homePages = pages)
        }
    }

    fun addHomePage() {
        graph.configRepository.updateAsync { cfg ->
            val newPage = HomePage(id = "page_${UUID.randomUUID()}")
            cfg.copy(homePages = cfg.homePages + newPage)
        }
    }

    fun removeHomePage(pageIndex: Int) {
        graph.configRepository.updateAsync { cfg ->
            if (cfg.homePages.size <= 1) return@updateAsync cfg
            val removed = cfg.homePages.getOrNull(pageIndex) ?: return@updateAsync cfg
            removed.items.filterIsInstance<HomeItem.WidgetItem>().forEach {
                graph.widgetHost.deleteAppWidgetId(it.appWidgetId)
            }
            cfg.copy(homePages = cfg.homePages.filterIndexed { idx, _ -> idx != pageIndex })
        }
    }

    fun toggleHiddenApp(appKey: String) {
        graph.configRepository.updateAsync { cfg ->
            val next = if (appKey in cfg.hiddenApps) cfg.hiddenApps - appKey else cfg.hiddenApps + appKey
            cfg.copy(hiddenApps = next)
        }
    }

    fun setCustomAppLabel(appKey: String, customLabel: String?) {
        graph.configRepository.updateAsync { cfg ->
            val next = if (customLabel.isNullOrBlank()) {
                cfg.customAppLabels - appKey
            } else {
                cfg.customAppLabels + (appKey to customLabel.trim())
            }
            cfg.copy(customAppLabels = next)
        }
    }

    fun assignAppCategory(appKey: String, categoryId: String) {
        graph.configRepository.updateAsync { cfg ->
            cfg.copy(appCategoryOverrides = cfg.appCategoryOverrides + (appKey to categoryId))
        }
    }

    fun addCustomCategory(name: String) {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) return
        graph.configRepository.updateAsync { cfg ->
            val cat = DrawerCategory(
                id = "cat_${UUID.randomUUID()}",
                name = trimmed,
                isBuiltIn = false
            )
            cfg.copy(customCategories = cfg.customCategories + cat)
        }
    }

    fun createDrawerFolder(name: String, categoryId: String, initialAppKey: String) {
        graph.configRepository.updateAsync { cfg ->
            val folder = DrawerFolder(
                id = "dfolder_${UUID.randomUUID()}",
                name = name.trim().ifEmpty { "Folder" },
                categoryId = categoryId,
                componentKeys = listOf(initialAppKey)
            )
            cfg.copy(drawerFolders = cfg.drawerFolders + folder)
        }
    }

    fun addAppToDrawerFolder(folderId: String, appKey: String) {
        graph.configRepository.updateAsync { cfg ->
            val updated = cfg.drawerFolders.map { folder ->
                if (folder.id == folderId) {
                    folder.copy(componentKeys = (folder.componentKeys + appKey).distinct())
                } else folder
            }
            cfg.copy(drawerFolders = updated)
        }
    }

    fun deleteDrawerFolder(folderId: String) {
        graph.configRepository.updateAsync { cfg ->
            cfg.copy(drawerFolders = cfg.drawerFolders.filterNot { it.id == folderId })
        }
    }

    fun selectIconPack(packageName: String?) {
        graph.iconPackManager.loadIconPack(packageName)
        graph.appCatalog.clearIconCache()
        graph.configRepository.updateAsync { it.copy(selectedIconPack = packageName) }
    }

    fun updateTheme(transform: (ArgonTheme) -> ArgonTheme) {
        graph.configRepository.updateAsync { cfg -> cfg.copy(theme = transform(cfg.theme)) }
    }

    fun updateHome(transform: (HomeConfig) -> HomeConfig) {
        graph.configRepository.updateAsync { cfg -> cfg.copy(home = transform(cfg.home)) }
    }

    fun updateDock(transform: (DockConfig) -> DockConfig) {
        graph.configRepository.updateAsync { cfg -> cfg.copy(dock = transform(cfg.dock)) }
    }

    fun updateDrawer(transform: (DrawerConfig) -> DrawerConfig) {
        graph.configRepository.updateAsync { cfg -> cfg.copy(drawer = transform(cfg.drawer)) }
    }

    fun updateGestures(transform: (GestureConfig) -> GestureConfig) {
        graph.configRepository.updateAsync { cfg -> cfg.copy(gestures = transform(cfg.gestures)) }
    }

    fun updateClock(transform: (ClockConfig) -> ClockConfig) {
        graph.configRepository.updateAsync { cfg -> cfg.copy(clock = transform(cfg.clock)) }
    }

    fun saveCurrentAsProfile(name: String) {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) return
        graph.configRepository.updateAsync { cfg ->
            val newId = "profile_${UUID.randomUUID()}"
            val savedCurrent = cfg.profiles.map { p ->
                if (p.id == cfg.activeProfileId) {
                    p.copy(homePages = cfg.homePages, dockItems = cfg.dockItems)
                } else p
            }
            val created = HomeProfile(
                id = newId,
                name = trimmed,
                homePages = cfg.homePages,
                dockItems = cfg.dockItems
            )
            cfg.copy(profiles = savedCurrent + created, activeProfileId = newId)
        }
    }

    fun switchProfile(profileId: String) {
        graph.configRepository.updateAsync { cfg ->
            val target = cfg.profiles.find { it.id == profileId } ?: return@updateAsync cfg
            val updatedProfiles = cfg.profiles.map { p ->
                if (p.id == cfg.activeProfileId) {
                    p.copy(homePages = cfg.homePages, dockItems = cfg.dockItems)
                } else p
            }
            cfg.copy(
                profiles = updatedProfiles,
                activeProfileId = profileId,
                homePages = target.homePages,
                dockItems = target.dockItems
            )
        }
    }

    fun deleteProfile(profileId: String) {
        graph.configRepository.updateAsync { cfg ->
            val remaining = cfg.profiles.filterNot { it.id == profileId }
            val nextActive = if (cfg.activeProfileId == profileId) {
                remaining.firstOrNull()?.id ?: "default"
            } else cfg.activeProfileId
            cfg.copy(profiles = remaining, activeProfileId = nextActive)
        }
    }

    fun exportThemeJson(): String = ArgonThemeEngine.exportThemeJson(uiState.value.config.theme)

    fun importThemeJson(raw: String): Result<Unit> {
        return ArgonThemeEngine.importThemeJson(raw).map { imported ->
            updateTheme { imported }
        }
    }

    fun exportFullConfigJson(): String = graph.configRepository.exportConfigJson()

    fun importFullConfigJson(raw: String, onResult: (Result<Unit>) -> Unit) {
        viewModelScope.launch {
            onResult(graph.configRepository.importConfigJson(raw))
        }
    }

    fun resetDefaults() {
        viewModelScope.launch {
            graph.configRepository.resetToDefaults()
        }
    }

    fun getAppIcon(entry: AppEntry) = graph.appCatalog.getIconBitmap(entry)

    fun openAppInfo(entry: AppEntry) = graph.appCatalog.openAppInfo(entry)

    fun requestUninstall(entry: AppEntry) = graph.appCatalog.requestUninstall(entry)

    class Factory(private val graph: AppGraph) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return LauncherViewModel(graph) as T
        }
    }
}

private data class UiOverlayState(
    val drawerOpen: Boolean,
    val studioOpen: Boolean,
    val searchFocused: Boolean,
    val openFolderId: String?,
    val editingWidgetId: String?
)
