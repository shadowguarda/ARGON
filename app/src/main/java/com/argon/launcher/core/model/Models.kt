package com.argon.launcher.core.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
enum class ThemeMode {
    SYSTEM, LIGHT, DARK, SOLAR
}

@Serializable
enum class IconShapeType {
    SYSTEM,
    CIRCLE,
    SQUIRCLE,
    ROUNDED_SQUARE,
    SQUARE,
    TEARDROP,
    HEXAGON,
    PEBBLE,
    VESSEL,
    PENTAGON,
    HEXAGON_ROUNDED,
    HEPTAGON,
    OCTAGON,
    CROP,
    FLOWER,
    PLATFORM
}

@Serializable
enum class IconGlassMode {
    OFF, FROSTED, CLEAR, SMOKED
}

@Serializable
enum class PageTransitionType {
    NONE,
    SIMPLE,
    ZOOM,
    ACCORDION,
    FLIP,
    DEPTH,
    CUBE,
    CARD_STACK,
    TABLET,
    REVOLVING_DOOR,
    FLIP_VERTICAL,
    IN_AND_OUT,
    GLASS,
    WIPE,
    ZOOM_FADE,
    THROW
}

@Serializable
enum class CategoryBarPosition {
    BOTTOM, LEFT, RIGHT
}

@Serializable
enum class ClockStyleType {
    DIGITAL, MINIMAL, BINARY, ORBIT, ANALOG
}

@Serializable
data class ClockConfig(
    val enabled: Boolean = true,
    val style: ClockStyleType = ClockStyleType.DIGITAL,
    val showDate: Boolean = true,
    val showBattery: Boolean = true,
    val showSeconds: Boolean = false,
    val use24Hour: Boolean = true,
    val sizeScale: Float = 1.0f
)

@Serializable
data class HomeProfile(
    val id: String,
    val name: String,
    val homePages: List<HomePage> = listOf(HomePage(id = "page_0")),
    val dockItems: List<HomeItem> = emptyList()
)

@Serializable
enum class DrawerLayoutType {
    GRID, LIST, PAGED
}

@Serializable
enum class DrawerSortMode {
    ALPHABETICAL, USAGE, RECENT, INSTALL_DATE, COLOR
}

@Serializable
enum class FontFamilyType {
    DEFAULT, SANS_SERIF, MONOSPACE, SERIF
}

@Serializable
enum class GestureActionType {
    NONE,
    OPEN_DRAWER,
    OPEN_SEARCH,
    EXPAND_NOTIFICATIONS,
    OPEN_QUICK_SETTINGS,
    LOCK_SCREEN,
    OPEN_RECENTS,
    OPEN_STUDIO,
    TOGGLE_DOCK
}

@Serializable
data class ArgonTheme(
    val id: String = "liquid_glass",
    val name: String = "Liquid Glass",
    val mode: ThemeMode = ThemeMode.DARK,
    val useDynamicColors: Boolean = true,
    val accentColorHex: String = "#38BDF8",
    val glassTintHex: String = "#1A2236",
    val backgroundGradientStartHex: String = "#0B1020",
    val backgroundGradientEndHex: String = "#162038",
    val blurRadiusDp: Float = 20f,
    val glassOpacity: Float = 0.62f,
    val surfaceCornerRadiusDp: Float = 24f,
    val iconCornerRadiusDp: Float = 16f,
    val iconShape: IconShapeType = IconShapeType.SQUIRCLE,
    val iconGlass: IconGlassMode = IconGlassMode.OFF,
    val cornerScale: Float = 1.0f,
    val tileBorderHex: String = "#414868",
    val focusBorderHex: String = "#38BDF8",
    val fontFamily: FontFamilyType = FontFamilyType.DEFAULT,
    val fontScale: Float = 1.0f,
    val animationSpeed: Float = 1.0f,
    val hapticFeedback: Boolean = true
)

@Serializable
data class HomeConfig(
    val columns: Int = 4,
    val rows: Int = 6,
    val iconSizeDp: Float = 56f,
    val showLabels: Boolean = true,
    val showSearchBar: Boolean = true,
    val lockLayout: Boolean = false,
    val infiniteScroll: Boolean = false,
    val pageTransition: PageTransitionType = PageTransitionType.DEPTH,
    val wallpaperDim: Float = 0.18f,
    val wallpaperParallax: Boolean = true,
    val autoAddNewApps: Boolean = false,
    val defaultPageIndex: Int = 0,
    val appTiles: Boolean = false,
    val tileBorderWidthDp: Float = 1f,
    val gapsInDp: Float = 8f,
    val gapsOutDp: Float = 14f
)

@Serializable
data class DockConfig(
    val enabled: Boolean = true,
    val slots: Int = 5,
    val iconSizeDp: Float = 52f,
    val showLabels: Boolean = false,
    val blurIntensity: Float = 22f,
    val opacity: Float = 0.68f,
    val cornerRadiusDp: Float = 28f,
    val showRecentStrip: Boolean = false
)

@Serializable
data class DrawerConfig(
    val layout: DrawerLayoutType = DrawerLayoutType.GRID,
    val columns: Int = 4,
    val sortMode: DrawerSortMode = DrawerSortMode.ALPHABETICAL,
    val showCategories: Boolean = true,
    val showIndexStrip: Boolean = true,
    val showSearchBar: Boolean = true,
    val moveIconsDown: Boolean = false,
    val stackFromBottom: Boolean = false,
    val showLabels: Boolean = true,
    val iconSizeDp: Float = 52f,
    val itemSpacingDp: Float = 12f,
    val blurIntensity: Float = 24f,
    val opacity: Float = 0.78f,
    val barPosition: CategoryBarPosition = CategoryBarPosition.BOTTOM,
    val showCategoryLabels: Boolean = true
)

@Serializable
data class GestureConfig(
    val swipeUp: GestureActionType = GestureActionType.OPEN_DRAWER,
    val swipeDown: GestureActionType = GestureActionType.EXPAND_NOTIFICATIONS,
    val doubleTap: GestureActionType = GestureActionType.LOCK_SCREEN,
    val pinchIn: GestureActionType = GestureActionType.OPEN_STUDIO,
    val twoFingerSwipeUp: GestureActionType = GestureActionType.OPEN_SEARCH
)

@Serializable
sealed interface HomeItem {
    val id: String
    val col: Int
    val row: Int
    val colSpan: Int
    val rowSpan: Int

    @Serializable
    @SerialName("app")
    data class AppShortcut(
        override val id: String,
        val componentKey: String,
        override val col: Int,
        override val row: Int,
        override val colSpan: Int = 1,
        override val rowSpan: Int = 1
    ) : HomeItem

    @Serializable
    @SerialName("widget")
    data class WidgetItem(
        override val id: String,
        val appWidgetId: Int,
        val providerPackage: String,
        val providerClass: String,
        override val col: Int,
        override val row: Int,
        override val colSpan: Int = 2,
        override val rowSpan: Int = 2
    ) : HomeItem

    @Serializable
    @SerialName("folder")
    data class FolderItem(
        override val id: String,
        val name: String,
        val componentKeys: List<String>,
        override val col: Int,
        override val row: Int,
        override val colSpan: Int = 1,
        override val rowSpan: Int = 1
    ) : HomeItem
}

@Serializable
data class HomePage(
    val id: String,
    val items: List<HomeItem> = emptyList()
)

@Serializable
data class DrawerCategory(
    val id: String,
    val name: String,
    val iconName: String = "Folder",
    val isBuiltIn: Boolean = false
)

@Serializable
data class DrawerFolder(
    val id: String,
    val name: String,
    val categoryId: String,
    val componentKeys: List<String> = emptyList()
)

@Serializable
data class ArgonConfig(
    val version: Int = 1,
    val theme: ArgonTheme = ArgonTheme(),
    val home: HomeConfig = HomeConfig(),
    val dock: DockConfig = DockConfig(),
    val drawer: DrawerConfig = DrawerConfig(),
    val gestures: GestureConfig = GestureConfig(),
    val clock: ClockConfig = ClockConfig(),
    val homePages: List<HomePage> = listOf(HomePage(id = "page_0")),
    val dockItems: List<HomeItem> = emptyList(),
    val profiles: List<HomeProfile> = emptyList(),
    val activeProfileId: String = "default",
    val hiddenApps: Set<String> = emptySet(),
    val customCategories: List<DrawerCategory> = emptyList(),
    val drawerFolders: List<DrawerFolder> = emptyList(),
    val appCategoryOverrides: Map<String, String> = emptyMap(),
    val appUsageCounts: Map<String, Int> = emptyMap(),
    val appLastUsed: Map<String, Long> = emptyMap(),
    val customAppLabels: Map<String, String> = emptyMap(),
    val selectedIconPack: String? = null,
    val homeSeeded: Boolean = false
)
