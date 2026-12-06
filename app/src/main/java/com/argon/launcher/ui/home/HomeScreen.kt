package com.argon.launcher.ui.home

import android.appwidget.AppWidgetProviderInfo
import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.argon.launcher.core.data.AppEntry
import com.argon.launcher.core.data.WidgetHostManager
import com.argon.launcher.core.model.HomeItem
import com.argon.launcher.core.model.HomePage
import com.argon.launcher.core.model.PageTransitionType
import com.argon.launcher.core.theme.ArgonResolvedPalette
import com.argon.launcher.designers.clock.ArgonClockWidget
import com.argon.launcher.ui.LauncherUiState
import com.argon.launcher.ui.LauncherViewModel
import com.argon.launcher.ui.components.ArgonAppIcon
import com.argon.launcher.ui.components.ArgonFolderIcon
import com.argon.launcher.ui.components.LiquidGlassSurface
import com.argon.launcher.ui.components.resolveComposeFontFamily
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    state: LauncherUiState,
    palette: ArgonResolvedPalette,
    widgetHost: WidgetHostManager,
    viewModel: LauncherViewModel,
    onPickWidget: (AppWidgetProviderInfo, Int) -> Unit
) {
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val config = state.config
    val fontFamily = remember(config.theme.fontFamily) {
        resolveComposeFontFamily(config.theme.fontFamily)
    }

    val pages = config.homePages.ifEmpty { listOf(HomePage("page_0")) }
    val pagerState = rememberPagerState(
        initialPage = config.home.defaultPageIndex.coerceIn(0, pages.lastIndex),
        pageCount = { pages.size }
    )

    var showHomeMenu by remember { mutableStateOf(false) }
    var showWidgetPicker by remember { mutableStateOf(false) }
    var contextItem by remember { mutableStateOf<Pair<Int, HomeItem>?>(null) }
    var renameTarget by remember { mutableStateOf<Pair<String, String>?>(null) } // id to currentName
    var verticalDragAccum by remember { mutableFloatStateOf(0f) }

    val statusPadding = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navPadding = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = config.home.wallpaperDim.coerceIn(0f, 0.75f)))
            .pointerInput(config.gestures) {
                detectTapGestures(
                    onDoubleTap = {
                        if (config.theme.hapticFeedback) {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        }
                        viewModel.executeGesture(context, config.gestures.doubleTap)
                    },
                    onLongPress = {
                        if (config.theme.hapticFeedback) {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        }
                        showHomeMenu = true
                    }
                )
            }
            .pointerInput(config.gestures) {
                detectVerticalDragGestures(
                    onDragStart = { verticalDragAccum = 0f },
                    onVerticalDrag = { _, dragAmount -> verticalDragAccum += dragAmount },
                    onDragEnd = {
                        when {
                            verticalDragAccum < -110f -> {
                                viewModel.executeGesture(context, config.gestures.swipeUp)
                            }
                            verticalDragAccum > 110f -> {
                                viewModel.executeGesture(context, config.gestures.swipeDown)
                            }
                        }
                        verticalDragAccum = 0f
                    }
                )
            }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = statusPadding + 8.dp, bottom = navPadding + 8.dp)
        ) {
            // Built-in Multi-Style Clock & Battery Widget
            ArgonClockWidget(
                clock = config.clock,
                palette = palette,
                fontFamily = fontFamily
            )

            // Optional Top Glass Search Pill
            if (config.home.showSearchBar) {
                LiquidGlassSurface(
                    palette = palette,
                    cornerRadius = config.theme.surfaceCornerRadiusDp.dp,
                    blurRadiusDp = config.theme.blurRadiusDp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 6.dp)
                        .height(48.dp)
                        .clickable { viewModel.openDrawer(focusSearch = true) }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = "Search",
                            tint = palette.accent,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "Search apps, math & web...",
                            color = palette.textSecondary,
                            fontFamily = fontFamily,
                            fontSize = (14f * config.theme.fontScale).sp,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = { viewModel.openStudio() },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Settings,
                                contentDescription = "ARGON Studio",
                                tint = palette.textSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            // Home Pages Pager
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) { pageIndex ->
                val pageOffset = (pagerState.currentPage - pageIndex) + pagerState.currentPageOffsetFraction
                val page = pages[pageIndex]

                HomePageGrid(
                    page = page,
                    pageIndex = pageIndex,
                    pageOffset = pageOffset,
                    transitionType = config.home.pageTransition,
                    state = state,
                    palette = palette,
                    widgetHost = widgetHost,
                    viewModel = viewModel,
                    onItemLongPress = { item ->
                        if (config.theme.hapticFeedback) {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        }
                        contextItem = pageIndex to item
                    },
                    modifier = Modifier.fillMaxSize()
                )
            }

            // Page Indicator Dots
            if (pages.size > 1) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    pages.forEachIndexed { idx, _ ->
                        val active = pagerState.currentPage == idx
                        Box(
                            modifier = Modifier
                                .padding(horizontal = 4.dp)
                                .size(if (active) 8.dp else 6.dp)
                                .clip(CircleShape)
                                .background(
                                    if (active) palette.accent
                                    else palette.textSecondary.copy(alpha = 0.4f)
                                )
                                .clickable {
                                    scope.launch { pagerState.animateScrollToPage(idx) }
                                }
                        )
                    }
                }
            }

            // Optional Recent Apps Strip
            if (config.dock.showRecentStrip) {
                val recentApps = remember(state.apps, config.appLastUsed, config.hiddenApps) {
                    state.apps
                        .filter { it.key !in config.hiddenApps && (config.appLastUsed[it.key] ?: 0L) > 0L }
                        .sortedByDescending { config.appLastUsed[it.key] ?: 0L }
                        .take(5)
                }
                if (recentApps.isNotEmpty()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        recentApps.forEach { app ->
                            ArgonAppIcon(
                                label = config.customAppLabels[app.key] ?: app.label,
                                bitmap = viewModel.getAppIcon(app),
                                palette = palette,
                                iconSize = 40.dp,
                                iconShape = config.theme.iconShape,
                                iconCornerRadiusDp = config.theme.iconCornerRadiusDp,
                                showLabel = false,
                                fontFamily = fontFamily,
                                fontScale = config.theme.fontScale,
                                badgeCount = state.badges[app.packageName] ?: 0,
                                onClick = { viewModel.launchApp(app) }
                            )
                        }
                    }
                }
            }

            // Glass Dock
            if (config.dock.enabled) {
                LiquidGlassSurface(
                    palette = palette.copy(
                        glassTint = palette.glassTint.copy(alpha = config.dock.opacity.coerceIn(0.15f, 0.95f))
                    ),
                    cornerRadius = config.dock.cornerRadiusDp.dp,
                    blurRadiusDp = config.dock.blurIntensity,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val dockItems = config.dockItems.take(config.dock.slots)
                        dockItems.forEach { item ->
                            if (item is HomeItem.AppShortcut) {
                                val app = state.appByKey[item.componentKey]
                                if (app != null) {
                                    ArgonAppIcon(
                                        label = config.customAppLabels[app.key] ?: app.label,
                                        bitmap = viewModel.getAppIcon(app),
                                        palette = palette,
                                        iconSize = config.dock.iconSizeDp.dp,
                                        iconShape = config.theme.iconShape,
                                        iconCornerRadiusDp = config.theme.iconCornerRadiusDp,
                                        showLabel = config.dock.showLabels,
                                        fontFamily = fontFamily,
                                        fontScale = config.theme.fontScale,
                                        badgeCount = state.badges[app.packageName] ?: 0,
                                        iconGlass = config.theme.iconGlass,
                                        onClick = { viewModel.launchApp(app) },
                                        onLongClick = { contextItem = -1 to item },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }

                        // Dedicated Drawer Button when dock has room or as quick anchor
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { viewModel.openDrawer() }
                                .padding(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(config.dock.iconSizeDp.dp)
                                    .clip(CircleShape)
                                    .background(palette.accent.copy(alpha = 0.20f))
                                    .border(1.dp, palette.accent.copy(alpha = 0.5f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Apps,
                                    contentDescription = "App Drawer",
                                    tint = palette.accent,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                            if (config.dock.showLabels) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Apps",
                                    color = palette.textPrimary,
                                    fontSize = (11f * config.theme.fontScale).sp,
                                    fontFamily = fontFamily
                                )
                            }
                        }
                    }
                }
            }
        }

        // Open Home Folder Glass Overlay
        val activeFolderPair = remember(state.openFolderId, pages) {
            state.openFolderId?.let { fId ->
                pages.mapIndexedNotNull { pIdx, page ->
                    page.items.filterIsInstance<HomeItem.FolderItem>().find { it.id == fId }
                        ?.let { pIdx to it }
                }.firstOrNull()
            }
        }

        AnimatedVisibility(
            visible = activeFolderPair != null,
            enter = fadeIn() + scaleIn(initialScale = 0.90f),
            exit = fadeOut() + scaleOut(targetScale = 0.90f)
        ) {
            activeFolderPair?.let { (pIdx, folder) ->
                HomeFolderOverlay(
                    folder = folder,
                    pageIndex = pIdx,
                    state = state,
                    palette = palette,
                    viewModel = viewModel,
                    onDismiss = { viewModel.openFolder(null) },
                    onRenameRequest = { renameTarget = folder.id to folder.name }
                )
            }
        }
    }

    // Long-press Home Empty Area Sheet
    if (showHomeMenu) {
        ModalBottomSheet(
            onDismissRequest = { showHomeMenu = false },
            containerColor = palette.surfaceBackground
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = "ARGON Home",
                    color = palette.textPrimary,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = fontFamily
                )
                Spacer(modifier = Modifier.height(14.dp))
                SheetActionRow(Icons.Rounded.Widgets, "Add Android Widget", palette) {
                    showHomeMenu = false
                    showWidgetPicker = true
                }
                SheetActionRow(Icons.Rounded.Settings, "ARGON Customization Studio", palette) {
                    showHomeMenu = false
                    viewModel.openStudio()
                }
                SheetActionRow(Icons.Rounded.Add, "Add Home Page", palette) {
                    showHomeMenu = false
                    viewModel.addHomePage()
                }
                if (pages.size > 1) {
                    SheetActionRow(Icons.Rounded.Delete, "Remove Current Page", palette) {
                        showHomeMenu = false
                        viewModel.removeHomePage(pagerState.currentPage)
                    }
                }
                SheetActionRow(Icons.Rounded.Wallpaper, "Change Wallpaper", palette) {
                    showHomeMenu = false
                    runCatching {
                        context.startActivity(
                            Intent(Intent.ACTION_SET_WALLPAPER)
                                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    // Widget Picker Bottom Sheet
    if (showWidgetPicker) {
        val providers = remember { widgetHost.getInstalledProviders() }
        ModalBottomSheet(
            onDismissRequest = { showWidgetPicker = false },
            containerColor = palette.surfaceBackground
        ) {
            Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)) {
                Text(
                    text = "Add Widget",
                    color = palette.textPrimary,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = fontFamily
                )
                Spacer(modifier = Modifier.height(12.dp))
                LazyColumn(
                    modifier = Modifier.height(380.dp),
                    contentPadding = PaddingValues(bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(providers) { info ->
                        val label = info.loadLabel(context.packageManager)
                        LiquidGlassSurface(
                            palette = palette,
                            cornerRadius = 16.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    showWidgetPicker = false
                                    onPickWidget(info, pagerState.currentPage)
                                }
                                .padding(14.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.Widgets,
                                    contentDescription = null,
                                    tint = palette.accent,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = label,
                                        color = palette.textPrimary,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 14.sp
                                    )
                                    Text(
                                        text = info.provider.packageName,
                                        color = palette.textSecondary,
                                        fontSize = 11.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Item Context Menu Sheet
    contextItem?.let { (pIdx, item) ->
        ModalBottomSheet(
            onDismissRequest = { contextItem = null },
            containerColor = palette.surfaceBackground
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                when (item) {
                    is HomeItem.AppShortcut -> {
                        val app = state.appByKey[item.componentKey]
                        Text(
                            text = app?.let { config.customAppLabels[it.key] ?: it.label } ?: "Shortcut",
                            color = palette.textPrimary,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        if (app != null) {
                            SheetActionRow(Icons.Rounded.Info, "App Info", palette) {
                                contextItem = null
                                viewModel.openAppInfo(app)
                            }
                            SheetActionRow(Icons.Rounded.Delete, "Uninstall", palette) {
                                contextItem = null
                                viewModel.requestUninstall(app)
                            }
                        }
                        SheetActionRow(Icons.Rounded.Close, if (pIdx == -1) "Remove from Dock" else "Remove from Home", palette) {
                            contextItem = null
                            if (pIdx == -1) viewModel.removeDockItem(item.id)
                            else viewModel.removeHomeItem(pIdx, item.id)
                        }
                    }
                    is HomeItem.FolderItem -> {
                        Text(
                            text = item.name,
                            color = palette.textPrimary,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        SheetActionRow(Icons.Rounded.Edit, "Rename Folder", palette) {
                            contextItem = null
                            renameTarget = item.id to item.name
                        }
                        SheetActionRow(Icons.Rounded.Delete, "Remove Folder", palette) {
                            contextItem = null
                            viewModel.removeHomeItem(pIdx, item.id)
                        }
                    }
                    is HomeItem.WidgetItem -> {
                        Text(
                            text = "Widget",
                            color = palette.textPrimary,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        SheetActionRow(Icons.Rounded.Edit, "Resize Widget", palette) {
                            contextItem = null
                            viewModel.setEditingWidget(item.id)
                        }
                        SheetActionRow(Icons.Rounded.Delete, "Remove Widget", palette) {
                            contextItem = null
                            viewModel.removeHomeItem(pIdx, item.id)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    // Rename Folder Dialog
    renameTarget?.let { (folderId, currentName) ->
        var draft by remember(folderId) { mutableStateOf(currentName) }
        AlertDialog(
            onDismissRequest = { renameTarget = null },
            title = { Text("Rename Folder") },
            text = {
                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.renameFolder(pagerState.currentPage, folderId, draft.ifBlank { "Folder" })
                    renameTarget = null
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { renameTarget = null }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun HomePageGrid(
    page: HomePage,
    pageIndex: Int,
    pageOffset: Float,
    transitionType: PageTransitionType,
    state: LauncherUiState,
    palette: ArgonResolvedPalette,
    widgetHost: WidgetHostManager,
    viewModel: LauncherViewModel,
    onItemLongPress: (HomeItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val density = LocalDensity.current
    val config = state.config
    val cols = config.home.columns.coerceIn(3, 8)
    val rows = config.home.rows.coerceIn(4, 10)
    val fontFamily = remember(config.theme.fontFamily) {
        resolveComposeFontFamily(config.theme.fontFamily)
    }

    var draggingId by remember { mutableStateOf<String?>(null) }
    var dragOffsetX by remember { mutableFloatStateOf(0f) }
    var dragOffsetY by remember { mutableFloatStateOf(0f) }

    BoxWithConstraints(
        modifier = modifier
            .padding(horizontal = config.home.gapsOutDp.dp, vertical = 8.dp)
            .graphicsLayer {
                if (abs(pageOffset) >= 1f) {
                    alpha = 0f
                } else {
                    alpha = 1f
                    val pageWidth = size.width
                    val pageHeight = size.height
                    when (transitionType) {
                        PageTransitionType.NONE -> Unit
                        PageTransitionType.SIMPLE -> {
                            translationX = -pageOffset * (1f - abs(pageOffset)) * pageWidth * 0.25f
                        }
                        PageTransitionType.ZOOM -> {
                            val s = (1f - abs(pageOffset) * 0.15f).coerceIn(0.85f, 1f)
                            scaleX = s
                            scaleY = s
                            alpha = (1f - abs(pageOffset) * 0.5f).coerceIn(0f, 1f)
                        }
                        PageTransitionType.ACCORDION -> {
                            transformOrigin = TransformOrigin(if (pageOffset < 0f) 0f else 1f, 0.5f)
                            scaleX = (1f - abs(pageOffset)).coerceIn(0f, 1f)
                        }
                        PageTransitionType.FLIP -> {
                            cameraDistance = 16f * density.density
                            rotationY = 180f * pageOffset
                            alpha = if (abs(pageOffset) > 0.5f) 0f else 1f
                        }
                        PageTransitionType.FLIP_VERTICAL -> {
                            cameraDistance = 16f * density.density
                            rotationX = -180f * pageOffset
                            alpha = if (abs(pageOffset) > 0.5f) 0f else 1f
                        }
                        PageTransitionType.DEPTH -> {
                            if (pageOffset < 0f) {
                                val s = (1f + pageOffset * 0.25f).coerceIn(0.75f, 1f)
                                scaleX = s
                                scaleY = s
                                alpha = (1f + pageOffset).coerceIn(0f, 1f)
                            }
                        }
                        PageTransitionType.CUBE -> {
                            cameraDistance = 16f * density.density
                            rotationY = -45f * pageOffset
                            transformOrigin = TransformOrigin(if (pageOffset < 0f) 1f else 0f, 0.5f)
                        }
                        PageTransitionType.CARD_STACK -> {
                            if (pageOffset < 0f) {
                                translationX = -pageOffset * pageWidth * 0.85f
                                val s = (1f + pageOffset * 0.1f).coerceIn(0.9f, 1f)
                                scaleX = s
                                scaleY = s
                                alpha = (1f + pageOffset).coerceIn(0f, 1f)
                            }
                        }
                        PageTransitionType.TABLET -> {
                            cameraDistance = 16f * density.density
                            rotationY = 25f * pageOffset
                            val s = (1f - abs(pageOffset) * 0.12f).coerceIn(0.88f, 1f)
                            scaleX = s
                            scaleY = s
                        }
                        PageTransitionType.REVOLVING_DOOR -> {
                            cameraDistance = 16f * density.density
                            transformOrigin = TransformOrigin(if (pageOffset < 0f) 0f else 1f, 0.5f)
                            rotationY = -60f * pageOffset
                        }
                        PageTransitionType.IN_AND_OUT -> {
                            val s = (1f - abs(pageOffset) * 0.35f).coerceIn(0.65f, 1f)
                            scaleX = s
                            scaleY = s
                        }
                        PageTransitionType.GLASS -> {
                            alpha = (1f - abs(pageOffset) * 0.85f).coerceIn(0f, 1f)
                            translationX = -pageOffset * pageWidth * 0.18f
                        }
                        PageTransitionType.WIPE -> {
                            alpha = (1f - abs(pageOffset)).coerceIn(0f, 1f)
                        }
                        PageTransitionType.ZOOM_FADE -> {
                            val s = (1f + abs(pageOffset) * 0.2f).coerceIn(1f, 1.2f)
                            scaleX = s
                            scaleY = s
                            alpha = (1f - abs(pageOffset) * 1.2f).coerceIn(0f, 1f)
                        }
                        PageTransitionType.THROW -> {
                            translationY = -abs(pageOffset) * pageHeight * 0.25f
                            rotationZ = pageOffset * 18f
                            alpha = (1f - abs(pageOffset)).coerceIn(0f, 1f)
                        }
                    }
                }
            }
    ) {
        val cellWidthPx = constraints.maxWidth.toFloat() / cols
        val cellHeightPx = constraints.maxHeight.toFloat() / rows
        val cellWidthDp = with(density) { cellWidthPx.toDp() }
        val cellHeightDp = with(density) { cellHeightPx.toDp() }

        page.items.forEach { item ->
            val isDragging = draggingId == item.id
            val baseX = item.col * cellWidthPx
            val baseY = item.row * cellHeightPx
            val x = (baseX + if (isDragging) dragOffsetX else 0f).roundToInt()
            val y = (baseY + if (isDragging) dragOffsetY else 0f).roundToInt()

            val itemWidthDp = cellWidthDp * item.colSpan
            val itemHeightDp = cellHeightDp * item.rowSpan

            Box(
                modifier = Modifier
                    .offset { IntOffset(x, y) }
                    .size(itemWidthDp, itemHeightDp)
                    .padding((config.home.gapsInDp / 2f).dp)
                    .then(
                        if (!config.home.lockLayout) {
                            Modifier.pointerInput(item.id, cols, rows, cellWidthPx, cellHeightPx) {
                                detectDragGesturesAfterLongPress(
                                    onDragStart = {
                                        draggingId = item.id
                                        dragOffsetX = 0f
                                        dragOffsetY = 0f
                                    },
                                    onDrag = { change, dragAmount ->
                                        change.consume()
                                        dragOffsetX += dragAmount.x
                                        dragOffsetY += dragAmount.y
                                    },
                                    onDragEnd = {
                                        val targetCol = ((baseX + dragOffsetX) / cellWidthPx).roundToInt()
                                            .coerceIn(0, (cols - item.colSpan).coerceAtLeast(0))
                                        val targetRow = ((baseY + dragOffsetY) / cellHeightPx).roundToInt()
                                            .coerceIn(0, (rows - item.rowSpan).coerceAtLeast(0))
                                        val occupant = page.items.firstOrNull {
                                            it.id != item.id && it.col == targetCol && it.row == targetRow
                                        }
                                        if (item is HomeItem.AppShortcut &&
                                            (occupant is HomeItem.AppShortcut || occupant is HomeItem.FolderItem)
                                        ) {
                                            viewModel.createFolderFromItems(pageIndex, item.id, occupant.id)
                                        } else {
                                            viewModel.moveHomeItem(pageIndex, item.id, targetCol, targetRow)
                                        }
                                        draggingId = null
                                        dragOffsetX = 0f
                                        dragOffsetY = 0f
                                    },
                                    onDragCancel = {
                                        draggingId = null
                                        dragOffsetX = 0f
                                        dragOffsetY = 0f
                                    }
                                )
                            }
                        } else Modifier
                    ),
                contentAlignment = Alignment.Center
            ) {
                when (item) {
                    is HomeItem.AppShortcut -> {
                        val app = state.appByKey[item.componentKey]
                        if (app != null) {
                            ArgonAppIcon(
                                label = config.customAppLabels[app.key] ?: app.label,
                                bitmap = viewModel.getAppIcon(app),
                                palette = palette,
                                iconSize = config.home.iconSizeDp.dp,
                                iconShape = config.theme.iconShape,
                                iconCornerRadiusDp = config.theme.iconCornerRadiusDp,
                                showLabel = config.home.showLabels,
                                fontFamily = fontFamily,
                                fontScale = config.theme.fontScale,
                                badgeCount = state.badges[app.packageName] ?: 0,
                                iconGlass = config.theme.iconGlass,
                                tileFramed = config.home.appTiles,
                                tileBorderWidthDp = config.home.tileBorderWidthDp,
                                cornerScale = config.theme.cornerScale,
                                onClick = { viewModel.launchApp(app) },
                                onLongClick = { onItemLongPress(item) }
                            )
                        }
                    }

                    is HomeItem.FolderItem -> {
                        val previews = item.componentKeys.take(4).map { key ->
                            state.appByKey[key]?.let { viewModel.getAppIcon(it) }
                        }
                        val totalBadges = item.componentKeys.sumOf { key ->
                            val pkg = state.appByKey[key]?.packageName
                            if (pkg != null) state.badges[pkg] ?: 0 else 0
                        }
                        ArgonFolderIcon(
                            name = item.name,
                            previewBitmaps = previews,
                            palette = palette,
                            iconSize = config.home.iconSizeDp.dp,
                            iconCornerRadiusDp = config.theme.iconCornerRadiusDp,
                            showLabel = config.home.showLabels,
                            fontFamily = fontFamily,
                            fontScale = config.theme.fontScale,
                            badgeCount = totalBadges,
                            onClick = { viewModel.openFolder(item.id) },
                            onLongClick = { onItemLongPress(item) }
                        )
                    }

                    is HomeItem.WidgetItem -> {
                        val isResizing = state.editingWidgetId == item.id
                        val widthDpInt = itemWidthDp.value.roundToInt().coerceAtLeast(48)
                        val heightDpInt = itemHeightDp.value.roundToInt().coerceAtLeast(48)
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(config.theme.surfaceCornerRadiusDp.dp))
                                .then(
                                    if (isResizing) Modifier.border(
                                        2.dp,
                                        palette.accent,
                                        RoundedCornerShape(config.theme.surfaceCornerRadiusDp.dp)
                                    ) else Modifier
                                )
                        ) {
                            AndroidView(
                                factory = { ctx ->
                                    widgetHost.createWidgetView(ctx, item.appWidgetId, widthDpInt, heightDpInt)
                                        ?: android.view.View(ctx)
                                },
                                update = { view ->
                                    if (view is android.appwidget.AppWidgetHostView) {
                                        widgetHost.updateWidgetSize(view, widthDpInt, heightDpInt)
                                    }
                                },
                                modifier = Modifier.fillMaxSize()
                            )

                            if (isResizing) {
                                LiquidGlassSurface(
                                    palette = palette,
                                    cornerRadius = 16.dp,
                                    modifier = Modifier
                                        .align(Alignment.BottomCenter)
                                        .padding(6.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        IconButton(
                                            onClick = {
                                                viewModel.resizeWidget(pageIndex, item.id, item.colSpan - 1, item.rowSpan)
                                            },
                                            modifier = Modifier.size(28.dp)
                                        ) {
                                            Icon(Icons.Rounded.Remove, "Narrower", tint = palette.textPrimary)
                                        }
                                        Text("W:${item.colSpan}", color = palette.textPrimary, fontSize = 11.sp)
                                        IconButton(
                                            onClick = {
                                                viewModel.resizeWidget(pageIndex, item.id, item.colSpan + 1, item.rowSpan)
                                            },
                                            modifier = Modifier.size(28.dp)
                                        ) {
                                            Icon(Icons.Rounded.Add, "Wider", tint = palette.textPrimary)
                                        }
                                        Spacer(modifier = Modifier.width(4.dp))
                                        IconButton(
                                            onClick = {
                                                viewModel.resizeWidget(pageIndex, item.id, item.colSpan, item.rowSpan - 1)
                                            },
                                            modifier = Modifier.size(28.dp)
                                        ) {
                                            Icon(Icons.Rounded.Remove, "Shorter", tint = palette.textPrimary)
                                        }
                                        Text("H:${item.rowSpan}", color = palette.textPrimary, fontSize = 11.sp)
                                        IconButton(
                                            onClick = {
                                                viewModel.resizeWidget(pageIndex, item.id, item.colSpan, item.rowSpan + 1)
                                            },
                                            modifier = Modifier.size(28.dp)
                                        ) {
                                            Icon(Icons.Rounded.Add, "Taller", tint = palette.textPrimary)
                                        }
                                        IconButton(
                                            onClick = { viewModel.setEditingWidget(null) },
                                            modifier = Modifier.size(28.dp)
                                        ) {
                                            Icon(Icons.Rounded.Check, "Done", tint = palette.accent)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeFolderOverlay(
    folder: HomeItem.FolderItem,
    pageIndex: Int,
    state: LauncherUiState,
    palette: ArgonResolvedPalette,
    viewModel: LauncherViewModel,
    onDismiss: () -> Unit,
    onRenameRequest: () -> Unit
) {
    val config = state.config
    val fontFamily = resolveComposeFontFamily(config.theme.fontFamily)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.45f))
            .clickable(onClick = onDismiss),
        contentAlignment = Alignment.Center
    ) {
        LiquidGlassSurface(
            palette = palette,
            cornerRadius = config.theme.surfaceCornerRadiusDp.dp,
            blurRadiusDp = config.theme.blurRadiusDp,
            modifier = Modifier
                .fillMaxWidth(0.86f)
                .clickable(enabled = false, onClick = {})
                .padding(20.dp)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = folder.name,
                        color = palette.textPrimary,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = fontFamily,
                        modifier = Modifier.clickable(onClick = onRenameRequest)
                    )
                    IconButton(onClick = onRenameRequest, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Rounded.Edit, "Rename", tint = palette.textSecondary, modifier = Modifier.size(18.dp))
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
                val apps = folder.componentKeys.mapNotNull { state.appByKey[it] }
                val rows = apps.chunked(3)
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    rows.forEach { rowApps ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            rowApps.forEach { app ->
                                ArgonAppIcon(
                                    label = config.customAppLabels[app.key] ?: app.label,
                                    bitmap = viewModel.getAppIcon(app),
                                    palette = palette,
                                    iconSize = 52.dp,
                                    iconShape = config.theme.iconShape,
                                    iconCornerRadiusDp = config.theme.iconCornerRadiusDp,
                                    showLabel = true,
                                    fontFamily = fontFamily,
                                    fontScale = config.theme.fontScale,
                                    badgeCount = state.badges[app.packageName] ?: 0,
                                    onClick = { viewModel.launchApp(app) },
                                    onLongClick = {
                                        viewModel.removeAppFromFolder(pageIndex, folder.id, app.key)
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            repeat(3 - rowApps.size) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SheetActionRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    palette: ArgonResolvedPalette,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = palette.accent, modifier = Modifier.size(22.dp))
        Spacer(modifier = Modifier.width(14.dp))
        Text(label, color = palette.textPrimary, fontSize = 15.sp, fontWeight = FontWeight.Medium)
    }
}
