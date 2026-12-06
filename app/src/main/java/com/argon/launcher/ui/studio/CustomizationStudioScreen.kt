package com.argon.launcher.ui.studio

import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.Gesture
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.argon.launcher.core.model.CategoryBarPosition
import com.argon.launcher.core.model.ClockStyleType
import com.argon.launcher.core.model.DrawerLayoutType
import com.argon.launcher.core.model.FontFamilyType
import com.argon.launcher.core.model.GestureActionType
import com.argon.launcher.core.model.IconGlassMode
import com.argon.launcher.core.model.IconShapeType
import com.argon.launcher.core.model.PageTransitionType
import com.argon.launcher.core.model.ThemeMode
import com.argon.launcher.core.theme.ArgonResolvedPalette
import com.argon.launcher.core.theme.ArgonThemeEngine
import com.argon.launcher.integrations.terminal.TerminalBridge
import com.argon.launcher.service.ArgonAccessibilityService
import com.argon.launcher.service.ArgonNotificationListener
import com.argon.launcher.ui.LauncherUiState
import com.argon.launcher.ui.LauncherViewModel
import com.argon.launcher.ui.components.LiquidGlassSurface
import com.argon.launcher.ui.components.resolveComposeFontFamily
import com.argon.launcher.ui.components.resolveIconShape
import kotlin.math.roundToInt

private enum class StudioSection(val title: String) {
    THEMES("Themes"),
    HOME("Home"),
    CLOCK("Clock"),
    DRAWER("Drawer"),
    DOCK("Dock"),
    ICONS("Icons"),
    GLASS("Glass & Type"),
    GESTURES("Gestures"),
    PROFILES("Profiles"),
    BACKUP("Backup")
}

@Composable
fun CustomizationStudioScreen(
    state: LauncherUiState,
    palette: ArgonResolvedPalette,
    viewModel: LauncherViewModel
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val config = state.config
    val theme = config.theme
    val fontFamily = remember(theme.fontFamily) { resolveComposeFontFamily(theme.fontFamily) }

    var activeSection by remember { mutableStateOf(StudioSection.THEMES) }
    var importJsonDialog by remember { mutableStateOf<String?>(null) } // "theme" or "config"
    var statusBanner by remember { mutableStateOf<String?>(null) }

    val statusPadding = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navPadding = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(palette.backgroundGradientStart, palette.backgroundGradientEnd)
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = statusPadding + 4.dp, bottom = navPadding + 8.dp)
        ) {
            // Top Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { viewModel.closeStudio() }) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back", tint = palette.textPrimary)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "ARGON Studio",
                        color = palette.textPrimary,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = fontFamily
                    )
                    Text(
                        text = "Your Android. Your Rules.",
                        color = palette.accent,
                        fontSize = 11.sp,
                        fontFamily = fontFamily
                    )
                }
            }

            // Live Interactive Preview
            StudioLivePreview(
                state = state,
                palette = palette,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
            )

            // Section Tabs
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(StudioSection.entries) { section ->
                    val selected = section == activeSection
                    LiquidGlassSurface(
                        palette = palette.copy(
                            glassTint = if (selected) palette.accent.copy(alpha = 0.25f) else palette.glassTint
                        ),
                        cornerRadius = 16.dp,
                        borderColor = if (selected) palette.accent else palette.glassBorder,
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { activeSection = section }
                    ) {
                        Text(
                            text = section.title,
                            color = if (selected) palette.accent else palette.textPrimary,
                            fontSize = 12.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                        )
                    }
                }
            }

            statusBanner?.let { msg ->
                Text(
                    text = msg,
                    color = palette.accent,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)
                )
            }

            // Section Content
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                when (activeSection) {
                    StudioSection.THEMES -> {
                        item {
                            SectionTitle("Theme Presets", palette)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                items(ArgonThemeEngine.presets) { preset ->
                                    val selected = theme.id == preset.id
                                    LiquidGlassSurface(
                                        palette = palette,
                                        cornerRadius = 18.dp,
                                        borderColor = if (selected) palette.accent else palette.glassBorder,
                                        modifier = Modifier
                                            .width(132.dp)
                                            .clip(RoundedCornerShape(18.dp))
                                            .clickable { viewModel.updateTheme { preset } }
                                    ) {
                                        Column(modifier = Modifier.padding(12.dp)) {
                                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(16.dp)
                                                        .clip(CircleShape)
                                                        .background(
                                                            ArgonThemeEngine.parseHexColor(
                                                                preset.accentColorHex,
                                                                palette.accent
                                                            )
                                                        )
                                                )
                                                Box(
                                                    modifier = Modifier
                                                        .size(16.dp)
                                                        .clip(CircleShape)
                                                        .background(
                                                            ArgonThemeEngine.parseHexColor(
                                                                preset.backgroundGradientStartHex,
                                                                Color.Black
                                                            )
                                                        )
                                                )
                                            }
                                            Spacer(modifier = Modifier.height(8.dp))
                                            Text(
                                                text = preset.name,
                                                color = palette.textPrimary,
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        item {
                            StudioCard(palette) {
                                EnumSelectorRow(
                                    title = "Theme Mode",
                                    options = ThemeMode.entries,
                                    selected = theme.mode,
                                    labelOf = { it.name.lowercase().replaceFirstChar(Char::uppercase) },
                                    palette = palette
                                ) { mode ->
                                    viewModel.updateTheme { it.copy(mode = mode) }
                                }
                                StudioToggleRow(
                                    title = "Dynamic Wallpaper Colors",
                                    subtitle = "Adapt accent from system wallpaper",
                                    checked = theme.useDynamicColors,
                                    palette = palette
                                ) { checked ->
                                    viewModel.updateTheme { it.copy(useDynamicColors = checked) }
                                }
                                AccentColorPickerRow(
                                    selectedHex = theme.accentColorHex,
                                    palette = palette
                                ) { hex ->
                                    viewModel.updateTheme {
                                        it.copy(useDynamicColors = false, accentColorHex = hex)
                                    }
                                }
                            }
                        }

                        item {
                            StudioCard(palette) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = {
                                            clipboard.setText(AnnotatedString(viewModel.exportThemeJson()))
                                            statusBanner = "Theme JSON copied to clipboard"
                                        },
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("Export Theme", color = palette.textPrimary, fontSize = 12.sp)
                                    }
                                    Button(
                                        onClick = { importJsonDialog = "theme" },
                                        colors = ButtonDefaults.buttonColors(containerColor = palette.accent),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("Import Theme", color = Color.White, fontSize = 12.sp)
                                    }
                                }
                            }
                        }
                    }

                    StudioSection.HOME -> {
                        item {
                            StudioCard(palette) {
                                StudioSliderRow(
                                    title = "Grid Columns",
                                    value = config.home.columns.toFloat(),
                                    range = 3f..8f,
                                    steps = 4,
                                    displayValue = "${config.home.columns}",
                                    palette = palette
                                ) { v -> viewModel.updateHome { it.copy(columns = v.roundToInt()) } }

                                StudioSliderRow(
                                    title = "Grid Rows",
                                    value = config.home.rows.toFloat(),
                                    range = 4f..10f,
                                    steps = 5,
                                    displayValue = "${config.home.rows}",
                                    palette = palette
                                ) { v -> viewModel.updateHome { it.copy(rows = v.roundToInt()) } }

                                StudioSliderRow(
                                    title = "Icon Size",
                                    value = config.home.iconSizeDp,
                                    range = 40f..72f,
                                    steps = 0,
                                    displayValue = "${config.home.iconSizeDp.roundToInt()} dp",
                                    palette = palette
                                ) { v -> viewModel.updateHome { it.copy(iconSizeDp = v) } }

                                StudioSliderRow(
                                    title = "Wallpaper Dim",
                                    value = config.home.wallpaperDim,
                                    range = 0f..0.65f,
                                    steps = 0,
                                    displayValue = "${(config.home.wallpaperDim * 100).roundToInt()}%",
                                    palette = palette
                                ) { v -> viewModel.updateHome { it.copy(wallpaperDim = v) } }

                                StudioToggleRow(
                                    title = "Framed App Tiles (Omarchy)",
                                    subtitle = "Render frosted bordered tiles around home icons",
                                    checked = config.home.appTiles,
                                    palette = palette
                                ) { v -> viewModel.updateHome { it.copy(appTiles = v) } }

                                StudioSliderRow(
                                    title = "Tile Border Width",
                                    value = config.home.tileBorderWidthDp,
                                    range = 0f..3f,
                                    steps = 0,
                                    displayValue = "${String.format("%.1f", config.home.tileBorderWidthDp)} dp",
                                    palette = palette
                                ) { v -> viewModel.updateHome { it.copy(tileBorderWidthDp = v) } }

                                StudioSliderRow(
                                    title = "Inner Grid Gaps",
                                    value = config.home.gapsInDp,
                                    range = 0f..20f,
                                    steps = 0,
                                    displayValue = "${config.home.gapsInDp.roundToInt()} dp",
                                    palette = palette
                                ) { v -> viewModel.updateHome { it.copy(gapsInDp = v) } }

                                StudioSliderRow(
                                    title = "Outer Edge Padding",
                                    value = config.home.gapsOutDp,
                                    range = 4f..32f,
                                    steps = 0,
                                    displayValue = "${config.home.gapsOutDp.roundToInt()} dp",
                                    palette = palette
                                ) { v -> viewModel.updateHome { it.copy(gapsOutDp = v) } }

                                StudioToggleRow(
                                    title = "Show App Labels",
                                    subtitle = "Display app names on home grid",
                                    checked = config.home.showLabels,
                                    palette = palette
                                ) { v -> viewModel.updateHome { it.copy(showLabels = v) } }

                                StudioToggleRow(
                                    title = "Top Search Pill",
                                    subtitle = "Quick glass search bar on home",
                                    checked = config.home.showSearchBar,
                                    palette = palette
                                ) { v -> viewModel.updateHome { it.copy(showSearchBar = v) } }

                                StudioToggleRow(
                                    title = "Lock Home Layout",
                                    subtitle = "Prevent accidental icon dragging",
                                    checked = config.home.lockLayout,
                                    palette = palette
                                ) { v -> viewModel.updateHome { it.copy(lockLayout = v) } }

                                EnumSelectorRow(
                                    title = "Page Transition",
                                    options = PageTransitionType.entries,
                                    selected = config.home.pageTransition,
                                    labelOf = { it.name.lowercase().replaceFirstChar(Char::uppercase) },
                                    palette = palette
                                ) { t -> viewModel.updateHome { it.copy(pageTransition = t) } }
                            }
                        }
                    }

                    StudioSection.DRAWER -> {
                        item {
                            StudioCard(palette) {
                                EnumSelectorRow(
                                    title = "Drawer Layout",
                                    options = DrawerLayoutType.entries,
                                    selected = config.drawer.layout,
                                    labelOf = { it.name.lowercase().replaceFirstChar(Char::uppercase) },
                                    palette = palette
                                ) { l -> viewModel.updateDrawer { it.copy(layout = l) } }

                                StudioSliderRow(
                                    title = "Drawer Columns",
                                    value = config.drawer.columns.toFloat(),
                                    range = 3f..7f,
                                    steps = 3,
                                    displayValue = "${config.drawer.columns}",
                                    palette = palette
                                ) { v -> viewModel.updateDrawer { it.copy(columns = v.roundToInt()) } }

                                StudioSliderRow(
                                    title = "Drawer Icon Size",
                                    value = config.drawer.iconSizeDp,
                                    range = 38f..68f,
                                    steps = 0,
                                    displayValue = "${config.drawer.iconSizeDp.roundToInt()} dp",
                                    palette = palette
                                ) { v -> viewModel.updateDrawer { it.copy(iconSizeDp = v) } }

                                StudioSliderRow(
                                    title = "Item Spacing",
                                    value = config.drawer.itemSpacingDp,
                                    range = 4f..24f,
                                    steps = 0,
                                    displayValue = "${config.drawer.itemSpacingDp.roundToInt()} dp",
                                    palette = palette
                                ) { v -> viewModel.updateDrawer { it.copy(itemSpacingDp = v) } }

                                StudioSliderRow(
                                    title = "Drawer Background Opacity",
                                    value = config.drawer.opacity,
                                    range = 0.35f..0.95f,
                                    steps = 0,
                                    displayValue = "${(config.drawer.opacity * 100).roundToInt()}%",
                                    palette = palette
                                ) { v -> viewModel.updateDrawer { it.copy(opacity = v) } }

                                StudioToggleRow(
                                    title = "Category Bar",
                                    subtitle = "Auto-organized app categories",
                                    checked = config.drawer.showCategories,
                                    palette = palette
                                ) { v -> viewModel.updateDrawer { it.copy(showCategories = v) } }

                                EnumSelectorRow(
                                    title = "Category Bar Position (Drawer)",
                                    options = CategoryBarPosition.entries,
                                    selected = config.drawer.barPosition,
                                    labelOf = { it.name.lowercase().replaceFirstChar(Char::uppercase) },
                                    palette = palette
                                ) { pos -> viewModel.updateDrawer { it.copy(barPosition = pos) } }

                                StudioToggleRow(
                                    title = "Category Bar Labels",
                                    subtitle = "Show names under category icons",
                                    checked = config.drawer.showCategoryLabels,
                                    palette = palette
                                ) { v -> viewModel.updateDrawer { it.copy(showCategoryLabels = v) } }

                                StudioToggleRow(
                                    title = "A–Z Index Strip",
                                    subtitle = "Fast-scroll alphabetical scrubber",
                                    checked = config.drawer.showIndexStrip,
                                    palette = palette
                                ) { v -> viewModel.updateDrawer { it.copy(showIndexStrip = v) } }

                                StudioToggleRow(
                                    title = "Move Icons Down",
                                    subtitle = "One-handed thumb reachability spacing",
                                    checked = config.drawer.moveIconsDown,
                                    palette = palette
                                ) { v -> viewModel.updateDrawer { it.copy(moveIconsDown = v) } }

                                StudioToggleRow(
                                    title = "Stack from Bottom",
                                    subtitle = "Reverse order for bottom-up access",
                                    checked = config.drawer.stackFromBottom,
                                    palette = palette
                                ) { v -> viewModel.updateDrawer { it.copy(stackFromBottom = v) } }
                            }
                        }
                    }

                    StudioSection.DOCK -> {
                        item {
                            StudioCard(palette) {
                                StudioToggleRow(
                                    title = "Show Glass Dock",
                                    subtitle = "Persistent bottom quick-launch bar",
                                    checked = config.dock.enabled,
                                    palette = palette
                                ) { v -> viewModel.updateDock { it.copy(enabled = v) } }

                                StudioToggleRow(
                                    title = "Recent Apps Strip",
                                    subtitle = "Show recently used apps above dock",
                                    checked = config.dock.showRecentStrip,
                                    palette = palette
                                ) { v -> viewModel.updateDock { it.copy(showRecentStrip = v) } }

                                StudioSliderRow(
                                    title = "Dock Slots",
                                    value = config.dock.slots.toFloat(),
                                    range = 3f..7f,
                                    steps = 3,
                                    displayValue = "${config.dock.slots}",
                                    palette = palette
                                ) { v -> viewModel.updateDock { it.copy(slots = v.roundToInt()) } }

                                StudioSliderRow(
                                    title = "Dock Icon Size",
                                    value = config.dock.iconSizeDp,
                                    range = 38f..64f,
                                    steps = 0,
                                    displayValue = "${config.dock.iconSizeDp.roundToInt()} dp",
                                    palette = palette
                                ) { v -> viewModel.updateDock { it.copy(iconSizeDp = v) } }

                                StudioSliderRow(
                                    title = "Dock Corner Radius",
                                    value = config.dock.cornerRadiusDp,
                                    range = 8f..36f,
                                    steps = 0,
                                    displayValue = "${config.dock.cornerRadiusDp.roundToInt()} dp",
                                    palette = palette
                                ) { v -> viewModel.updateDock { it.copy(cornerRadiusDp = v) } }

                                StudioSliderRow(
                                    title = "Dock Glass Opacity",
                                    value = config.dock.opacity,
                                    range = 0.2f..0.95f,
                                    steps = 0,
                                    displayValue = "${(config.dock.opacity * 100).roundToInt()}%",
                                    palette = palette
                                ) { v -> viewModel.updateDock { it.copy(opacity = v) } }
                            }
                        }
                    }

                    StudioSection.ICONS -> {
                        item {
                            StudioCard(palette) {
                                EnumSelectorRow(
                                    title = "Icon Shape",
                                    options = IconShapeType.entries,
                                    selected = theme.iconShape,
                                    labelOf = { it.name.lowercase().replace('_', ' ').replaceFirstChar(Char::uppercase) },
                                    palette = palette
                                ) { shape -> viewModel.updateTheme { it.copy(iconShape = shape) } }

                                EnumSelectorRow(
                                    title = "Icon Glass (Supernova)",
                                    options = IconGlassMode.entries,
                                    selected = theme.iconGlass,
                                    labelOf = { it.name.lowercase().replaceFirstChar(Char::uppercase) },
                                    palette = palette
                                ) { glass -> viewModel.updateTheme { it.copy(iconGlass = glass) } }

                                StudioSliderRow(
                                    title = "Icon Corner Radius",
                                    value = theme.iconCornerRadiusDp,
                                    range = 4f..28f,
                                    steps = 0,
                                    displayValue = "${theme.iconCornerRadiusDp.roundToInt()} dp",
                                    palette = palette
                                ) { v -> viewModel.updateTheme { it.copy(iconCornerRadiusDp = v) } }
                            }
                        }

                        item {
                            StudioCard(palette) {
                                Text(
                                    text = "Icon Packs",
                                    color = palette.textPrimary,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                IconPackRow(
                                    label = "System Default",
                                    selected = config.selectedIconPack == null,
                                    palette = palette
                                ) { viewModel.selectIconPack(null) }

                                state.iconPacks.forEach { pack ->
                                    IconPackRow(
                                        label = pack.label,
                                        selected = config.selectedIconPack == pack.packageName,
                                        palette = palette
                                    ) { viewModel.selectIconPack(pack.packageName) }
                                }
                                if (state.iconPacks.isEmpty()) {
                                    Text(
                                        text = "Install any ADW or Nova compatible icon pack to apply it here.",
                                        color = palette.textSecondary,
                                        fontSize = 12.sp,
                                        modifier = Modifier.padding(top = 4.dp)
                                    )
                                }
                            }
                        }
                    }

                    StudioSection.GLASS -> {
                        item {
                            StudioCard(palette) {
                                StudioSliderRow(
                                    title = "Glass Blur Radius",
                                    value = theme.blurRadiusDp,
                                    range = 0f..36f,
                                    steps = 0,
                                    displayValue = "${theme.blurRadiusDp.roundToInt()} dp",
                                    palette = palette
                                ) { v -> viewModel.updateTheme { it.copy(blurRadiusDp = v) } }

                                StudioSliderRow(
                                    title = "Glass Surface Opacity",
                                    value = theme.glassOpacity,
                                    range = 0.2f..0.92f,
                                    steps = 0,
                                    displayValue = "${(theme.glassOpacity * 100).roundToInt()}%",
                                    palette = palette
                                ) { v -> viewModel.updateTheme { it.copy(glassOpacity = v) } }

                                StudioSliderRow(
                                    title = "Surface Corner Radius",
                                    value = theme.surfaceCornerRadiusDp,
                                    range = 8f..36f,
                                    steps = 0,
                                    displayValue = "${theme.surfaceCornerRadiusDp.roundToInt()} dp",
                                    palette = palette
                                ) { v -> viewModel.updateTheme { it.copy(surfaceCornerRadiusDp = v) } }

                                StudioSliderRow(
                                    title = "Corner Scale (0 = Square)",
                                    value = theme.cornerScale,
                                    range = 0f..2f,
                                    steps = 0,
                                    displayValue = "${String.format("%.2f", theme.cornerScale)}x",
                                    palette = palette
                                ) { v -> viewModel.updateTheme { it.copy(cornerScale = v) } }

                                EnumSelectorRow(
                                    title = "Typography",
                                    options = FontFamilyType.entries,
                                    selected = theme.fontFamily,
                                    labelOf = { it.name.lowercase().replace('_', ' ').replaceFirstChar(Char::uppercase) },
                                    palette = palette
                                ) { f -> viewModel.updateTheme { it.copy(fontFamily = f) } }

                                StudioSliderRow(
                                    title = "Font Scale",
                                    value = theme.fontScale,
                                    range = 0.8f..1.3f,
                                    steps = 0,
                                    displayValue = "${String.format("%.2f", theme.fontScale)}x",
                                    palette = palette
                                ) { v -> viewModel.updateTheme { it.copy(fontScale = v) } }

                                StudioSliderRow(
                                    title = "Animation Speed",
                                    value = theme.animationSpeed,
                                    range = 0.5f..1.5f,
                                    steps = 0,
                                    displayValue = "${String.format("%.1f", theme.animationSpeed)}x",
                                    palette = palette
                                ) { v -> viewModel.updateTheme { it.copy(animationSpeed = v) } }

                                StudioToggleRow(
                                    title = "Haptic Feedback",
                                    subtitle = "Tactile response on gestures & long-press",
                                    checked = theme.hapticFeedback,
                                    palette = palette
                                ) { v -> viewModel.updateTheme { it.copy(hapticFeedback = v) } }
                            }
                        }
                    }

                    StudioSection.GESTURES -> {
                        item {
                            StudioCard(palette) {
                                EnumSelectorRow(
                                    title = "Swipe Up",
                                    options = GestureActionType.entries,
                                    selected = config.gestures.swipeUp,
                                    labelOf = ::gestureLabel,
                                    palette = palette
                                ) { a -> viewModel.updateGestures { it.copy(swipeUp = a) } }

                                EnumSelectorRow(
                                    title = "Swipe Down",
                                    options = GestureActionType.entries,
                                    selected = config.gestures.swipeDown,
                                    labelOf = ::gestureLabel,
                                    palette = palette
                                ) { a -> viewModel.updateGestures { it.copy(swipeDown = a) } }

                                EnumSelectorRow(
                                    title = "Double Tap",
                                    options = GestureActionType.entries,
                                    selected = config.gestures.doubleTap,
                                    labelOf = ::gestureLabel,
                                    palette = palette
                                ) { a -> viewModel.updateGestures { it.copy(doubleTap = a) } }
                            }
                        }

                        item {
                            StudioCard(palette) {
                                Text(
                                    text = "System Permissions & Default Home",
                                    color = palette.textPrimary,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Button(
                                    onClick = {
                                        runCatching {
                                            context.startActivity(
                                                Intent(Settings.ACTION_HOME_SETTINGS)
                                                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                            )
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = palette.accent),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Set ARGON as Default Launcher", color = Color.White)
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                OutlinedButton(
                                    onClick = {
                                        runCatching {
                                            context.startActivity(
                                                Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
                                                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                            )
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    val enabled = ArgonAccessibilityService.isEnabled()
                                    Text(
                                        text = if (enabled) "Accessibility Service: Enabled" else "Enable Accessibility (Lock Screen)",
                                        color = palette.textPrimary
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                OutlinedButton(
                                    onClick = {
                                        runCatching {
                                            context.startActivity(
                                                Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)
                                                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                            )
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    val connected = ArgonNotificationListener.isConnected()
                                    Text(
                                        text = if (connected) "Notification Badges: Active" else "Enable Notification Badges",
                                        color = palette.textPrimary
                                    )
                                }
                            }
                        }
                    }

                    StudioSection.CLOCK -> {
                        item {
                            StudioCard(palette) {
                                StudioToggleRow(
                                    title = "Show Clock Widget",
                                    subtitle = "Built-in multi-style clock & battery readout",
                                    checked = config.clock.enabled,
                                    palette = palette
                                ) { v -> viewModel.updateClock { it.copy(enabled = v) } }

                                EnumSelectorRow(
                                    title = "Clock Style",
                                    options = ClockStyleType.entries,
                                    selected = config.clock.style,
                                    labelOf = { it.name.lowercase().replaceFirstChar(Char::uppercase) },
                                    palette = palette
                                ) { s -> viewModel.updateClock { it.copy(style = s) } }

                                StudioToggleRow(
                                    title = "24-Hour Format",
                                    subtitle = "Use 24h instead of 12h AM/PM",
                                    checked = config.clock.use24Hour,
                                    palette = palette
                                ) { v -> viewModel.updateClock { it.copy(use24Hour = v) } }

                                StudioToggleRow(
                                    title = "Show Date",
                                    subtitle = "Display day and date below clock",
                                    checked = config.clock.showDate,
                                    palette = palette
                                ) { v -> viewModel.updateClock { it.copy(showDate = v) } }

                                StudioToggleRow(
                                    title = "Show Battery",
                                    subtitle = "Live battery percentage & charging icon",
                                    checked = config.clock.showBattery,
                                    palette = palette
                                ) { v -> viewModel.updateClock { it.copy(showBattery = v) } }

                                StudioToggleRow(
                                    title = "Show Seconds",
                                    subtitle = "Live 1-second tick updates",
                                    checked = config.clock.showSeconds,
                                    palette = palette
                                ) { v -> viewModel.updateClock { it.copy(showSeconds = v) } }

                                StudioSliderRow(
                                    title = "Clock Size Scale",
                                    value = config.clock.sizeScale,
                                    range = 0.7f..1.4f,
                                    steps = 0,
                                    displayValue = "${String.format("%.2f", config.clock.sizeScale)}x",
                                    palette = palette
                                ) { v -> viewModel.updateClock { it.copy(sizeScale = v) } }
                            }
                        }
                    }

                    StudioSection.PROFILES -> {
                        item {
                            var newProfileName by remember { mutableStateOf("") }
                            StudioCard(palette) {
                                Text(
                                    text = "Home Screen Profiles (ARK-inspired)",
                                    color = palette.textPrimary,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedTextField(
                                        value = newProfileName,
                                        onValueChange = { newProfileName = it },
                                        label = { Text("Profile Name") },
                                        singleLine = true,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Button(
                                        onClick = {
                                            viewModel.saveCurrentAsProfile(newProfileName)
                                            newProfileName = ""
                                            statusBanner = "Home profile saved"
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = palette.accent)
                                    ) {
                                        Text("Save", color = Color.White)
                                    }
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                config.profiles.forEach { profile ->
                                    val active = profile.id == config.activeProfileId
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(if (active) palette.accent.copy(alpha = 0.18f) else Color.Transparent)
                                            .clickable { viewModel.switchProfile(profile.id) }
                                            .padding(horizontal = 12.dp, vertical = 10.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = if (active) "${profile.name} (Active)" else profile.name,
                                            color = if (active) palette.accent else palette.textPrimary,
                                            fontWeight = FontWeight.Medium
                                        )
                                        Text(
                                            text = "Delete",
                                            color = Color(0xFFF87171),
                                            fontSize = 12.sp,
                                            modifier = Modifier.clickable { viewModel.deleteProfile(profile.id) }
                                        )
                                    }
                                }
                                if (config.profiles.isEmpty()) {
                                    Text(
                                        text = "Save your current home & dock layout as a switchable profile (e.g. Work, Weekend, Minimal).",
                                        color = palette.textSecondary,
                                        fontSize = 12.sp
                                    )
                                }
                            }
                        }

                        item {
                            val terminals = remember { TerminalBridge.findInstalledTerminals(context) }
                            StudioCard(palette) {
                                Text(
                                    text = "Terminal Integration",
                                    color = palette.textPrimary,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                if (terminals.isEmpty()) {
                                    Text(
                                        text = "No supported terminal app detected (Termux, ConnectBot). Install Termux to launch terminal sessions directly from ARGON.",
                                        color = palette.textSecondary,
                                        fontSize = 12.sp
                                    )
                                } else {
                                    terminals.forEach { term ->
                                        OutlinedButton(
                                            onClick = { TerminalBridge.launchTerminal(context, term.packageName) },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 4.dp)
                                        ) {
                                            Text("Launch ${term.label}", color = palette.textPrimary)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    StudioSection.BACKUP -> {
                        item {
                            StudioCard(palette) {
                                Text(
                                    text = "Configuration Backup & Restore",
                                    color = palette.textPrimary,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Button(
                                    onClick = {
                                        clipboard.setText(AnnotatedString(viewModel.exportFullConfigJson()))
                                        statusBanner = "Full ARGON config JSON copied to clipboard"
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = palette.accent),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Export Full Config JSON", color = Color.White)
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                OutlinedButton(
                                    onClick = { importJsonDialog = "config" },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Import Full Config JSON", color = palette.textPrimary)
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                OutlinedButton(
                                    onClick = {
                                        viewModel.resetDefaults()
                                        statusBanner = "ARGON reset to factory defaults"
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Reset to Defaults", color = Color(0xFFF87171))
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    importJsonDialog?.let { mode ->
        var rawJson by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { importJsonDialog = null },
            title = { Text(if (mode == "theme") "Import Theme JSON" else "Import Config JSON") },
            text = {
                OutlinedTextField(
                    value = rawJson,
                    onValueChange = { rawJson = it },
                    label = { Text("Paste JSON here") },
                    maxLines = 8
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    if (mode == "theme") {
                        val res = viewModel.importThemeJson(rawJson)
                        statusBanner = if (res.isSuccess) "Theme imported!" else "Invalid theme JSON"
                        importJsonDialog = null
                    } else {
                        viewModel.importFullConfigJson(rawJson) { res ->
                            statusBanner = if (res.isSuccess) "Config imported!" else "Invalid config JSON"
                        }
                        importJsonDialog = null
                    }
                }) { Text("Import") }
            },
            dismissButton = {
                TextButton(onClick = { importJsonDialog = null }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun StudioLivePreview(
    state: LauncherUiState,
    palette: ArgonResolvedPalette,
    modifier: Modifier = Modifier
) {
    val config = state.config
    val theme = config.theme
    val fontFamily = resolveComposeFontFamily(theme.fontFamily)
    val iconShape = resolveIconShape(theme.iconShape, theme.iconCornerRadiusDp * 0.65f)

    LiquidGlassSurface(
        palette = palette,
        cornerRadius = theme.surfaceCornerRadiusDp.dp,
        blurRadiusDp = theme.blurRadiusDp,
        modifier = modifier.height(148.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.linearGradient(
                        listOf(palette.backgroundGradientStart, palette.backgroundGradientEnd)
                    )
                )
                .background(Color.Black.copy(alpha = config.home.wallpaperDim * 0.6f))
                .padding(12.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                if (config.home.showSearchBar) {
                    LiquidGlassSurface(
                        palette = palette,
                        cornerRadius = (theme.surfaceCornerRadiusDp * 0.7f).dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(26.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.Search, null, tint = palette.accent, modifier = Modifier.size(13.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Live Preview • ${theme.name}",
                                color = palette.textSecondary,
                                fontSize = (10f * theme.fontScale).sp,
                                fontFamily = fontFamily
                            )
                        }
                    }
                }

                // Sample Icon Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    val sampleColors = listOf(
                        palette.accent,
                        Color(0xFF818CF8),
                        Color(0xFF34D399),
                        Color(0xFFF472B6)
                    )
                    val sampleLabels = listOf("Phone", "Browser", "Camera", "Studio")
                    sampleColors.forEachIndexed { idx, color ->
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(
                                modifier = Modifier
                                    .size((config.home.iconSizeDp * 0.56f).dp)
                                    .clip(iconShape)
                                    .background(color.copy(alpha = 0.85f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = sampleLabels[idx].take(1),
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            }
                            if (config.home.showLabels) {
                                Text(
                                    text = sampleLabels[idx],
                                    color = palette.textPrimary,
                                    fontSize = (8.5f * theme.fontScale).sp,
                                    fontFamily = fontFamily
                                )
                            }
                        }
                    }
                }

                // Sample Dock
                if (config.dock.enabled) {
                    LiquidGlassSurface(
                        palette = palette.copy(glassTint = palette.glassTint.copy(alpha = config.dock.opacity)),
                        cornerRadius = (config.dock.cornerRadiusDp * 0.7f).dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(30.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxSize(),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            repeat(config.dock.slots.coerceAtMost(5)) {
                                Box(
                                    modifier = Modifier
                                        .size(16.dp)
                                        .clip(iconShape)
                                        .background(palette.accent.copy(alpha = 0.6f))
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionTitle(title: String, palette: ArgonResolvedPalette) {
    Text(
        text = title,
        color = palette.textPrimary,
        fontSize = 15.sp,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.padding(bottom = 8.dp)
    )
}

@Composable
private fun StudioCard(
    palette: ArgonResolvedPalette,
    content: @Composable () -> Unit
) {
    LiquidGlassSurface(
        palette = palette,
        cornerRadius = 20.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            content()
        }
    }
}

@Composable
private fun StudioSliderRow(
    title: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    steps: Int,
    displayValue: String,
    palette: ArgonResolvedPalette,
    onValueChange: (Float) -> Unit
) {
    Column(modifier = Modifier.padding(vertical = 4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(title, color = palette.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.Medium)
            Text(displayValue, color = palette.accent, fontSize = 13.sp, fontWeight = FontWeight.Bold)
        }
        Slider(
            value = value.coerceIn(range.start, range.endInclusive),
            onValueChange = onValueChange,
            valueRange = range,
            steps = steps,
            colors = SliderDefaults.colors(
                thumbColor = palette.accent,
                activeTrackColor = palette.accent
            )
        )
    }
}

@Composable
private fun StudioToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    palette: ArgonResolvedPalette,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, color = palette.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.Medium)
            Text(subtitle, color = palette.textSecondary, fontSize = 11.sp)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = palette.accent)
        )
    }
}

@Composable
private fun <T> EnumSelectorRow(
    title: String,
    options: List<T>,
    selected: T,
    labelOf: (T) -> String,
    palette: ArgonResolvedPalette,
    onSelect: (T) -> Unit
) {
    Column(modifier = Modifier.padding(vertical = 6.dp)) {
        Text(title, color = palette.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.Medium)
        Spacer(modifier = Modifier.height(6.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(options) { opt ->
                val isSelected = opt == selected
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            if (isSelected) palette.accent else palette.glassTint.copy(alpha = 0.4f)
                        )
                        .clickable { onSelect(opt) }
                        .padding(horizontal = 12.dp, vertical = 7.dp)
                ) {
                    Text(
                        text = labelOf(opt),
                        color = if (isSelected) Color.White else palette.textPrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

@Composable
private fun AccentColorPickerRow(
    selectedHex: String,
    palette: ArgonResolvedPalette,
    onSelectHex: (String) -> Unit
) {
    val swatches = listOf("#38BDF8", "#818CF8", "#34D399", "#F472B6", "#FB923C", "#EF4444", "#FACC15")
    Column(modifier = Modifier.padding(vertical = 6.dp)) {
        Text("Accent Color", color = palette.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.Medium)
        Spacer(modifier = Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            swatches.forEach { hex ->
                val c = ArgonThemeEngine.parseHexColor(hex, palette.accent)
                val selected = selectedHex.equals(hex, ignoreCase = true)
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(c)
                        .then(
                            if (selected) Modifier.border(2.dp, Color.White, CircleShape)
                            else Modifier
                        )
                        .clickable { onSelectHex(hex) }
                )
            }
        }
    }
}

@Composable
private fun IconPackRow(
    label: String,
    selected: Boolean,
    palette: ArgonResolvedPalette,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(if (selected) palette.accent.copy(alpha = 0.2f) else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = palette.textPrimary, fontSize = 14.sp)
        if (selected) {
            Text("Active", color = palette.accent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
    }
}

private fun gestureLabel(action: GestureActionType): String = when (action) {
    GestureActionType.NONE -> "None"
    GestureActionType.OPEN_DRAWER -> "App Drawer"
    GestureActionType.OPEN_SEARCH -> "Search"
    GestureActionType.EXPAND_NOTIFICATIONS -> "Notifications"
    GestureActionType.OPEN_QUICK_SETTINGS -> "Quick Settings"
    GestureActionType.LOCK_SCREEN -> "Lock Screen"
    GestureActionType.OPEN_RECENTS -> "Recents"
    GestureActionType.OPEN_STUDIO -> "ARGON Studio"
    GestureActionType.TOGGLE_DOCK -> "Toggle Dock"
}
