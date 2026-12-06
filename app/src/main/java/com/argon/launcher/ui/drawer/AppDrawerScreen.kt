package com.argon.launcher.ui.drawer

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.Sort
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.Work
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.argon.launcher.core.data.AppCategorizer
import com.argon.launcher.core.data.AppEntry
import com.argon.launcher.core.model.CategoryBarPosition
import com.argon.launcher.core.model.DrawerCategory
import com.argon.launcher.core.model.DrawerFolder
import com.argon.launcher.core.model.DrawerLayoutType
import com.argon.launcher.core.model.DrawerSortMode
import com.argon.launcher.core.search.SearchResultItem
import com.argon.launcher.core.theme.ArgonResolvedPalette
import com.argon.launcher.ui.LauncherUiState
import com.argon.launcher.ui.LauncherViewModel
import com.argon.launcher.ui.components.ArgonAppIcon
import com.argon.launcher.ui.components.ArgonFolderIcon
import com.argon.launcher.ui.components.LiquidGlassSurface
import com.argon.launcher.ui.components.resolveComposeFontFamily
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppDrawerScreen(
    state: LauncherUiState,
    palette: ArgonResolvedPalette,
    viewModel: LauncherViewModel
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val config = state.config
    val drawerCfg = config.drawer
    val fontFamily = remember(config.theme.fontFamily) {
        resolveComposeFontFamily(config.theme.fontFamily)
    }

    var searchQuery by remember { mutableStateOf("") }
    var selectedCategoryId by remember { mutableStateOf("all") }
    var showMenu by remember { mutableStateOf(false) }
    var showSortMenu by remember { mutableStateOf(false) }
    var showHiddenAppsDialog by remember { mutableStateOf(false) }
    var showNewCategoryDialog by remember { mutableStateOf(false) }
    var selectedAppForMenu by remember { mutableStateOf<AppEntry?>(null) }
    var renameAppTarget by remember { mutableStateOf<AppEntry?>(null) }
    var categoryAssignTarget by remember { mutableStateOf<AppEntry?>(null) }
    var folderCreateTarget by remember { mutableStateOf<AppEntry?>(null) }
    var openDrawerFolder by remember { mutableStateOf<DrawerFolder?>(null) }

    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(state.isSearchFocused) {
        if (state.isSearchFocused) {
            runCatching { focusRequester.requestFocus() }
        }
    }

    val allCategories = remember(config.customCategories) {
        AppCategorizer.builtInCategories + config.customCategories
    }

    val visibleApps = remember(
        state.apps,
        config.hiddenApps,
        config.customAppLabels,
        config.appCategoryOverrides,
        config.appUsageCounts,
        config.appLastUsed,
        selectedCategoryId,
        drawerCfg.sortMode,
        drawerCfg.stackFromBottom
    ) {
        val filtered = state.apps.filter { app ->
            if (app.key in config.hiddenApps) return@filter false
            if (selectedCategoryId == "all") return@filter true
            val cat = config.appCategoryOverrides[app.key] ?: app.defaultCategoryId
            cat == selectedCategoryId
        }

        val sorted = when (drawerCfg.sortMode) {
            DrawerSortMode.ALPHABETICAL -> filtered.sortedBy {
                (config.customAppLabels[it.key] ?: it.label).lowercase()
            }
            DrawerSortMode.USAGE -> filtered.sortedByDescending {
                config.appUsageCounts[it.key] ?: 0
            }
            DrawerSortMode.RECENT -> filtered.sortedByDescending {
                config.appLastUsed[it.key] ?: 0L
            }
            DrawerSortMode.INSTALL_DATE -> filtered.sortedByDescending { it.installTimeMs }
            DrawerSortMode.COLOR -> filtered.sortedBy { it.dominantHue }
        }

        if (drawerCfg.stackFromBottom) sorted.reversed() else sorted
    }

    val categoryFolders = remember(config.drawerFolders, selectedCategoryId) {
        if (selectedCategoryId == "all") config.drawerFolders
        else config.drawerFolders.filter { it.categoryId == selectedCategoryId }
    }

    val recentApps = remember(state.apps, config.appLastUsed, config.hiddenApps) {
        state.apps
            .filter { it.key !in config.hiddenApps && (config.appLastUsed[it.key] ?: 0L) > 0L }
            .sortedByDescending { config.appLastUsed[it.key] ?: 0L }
            .take(5)
    }

    val searchResults = remember(searchQuery, state.apps, config.hiddenApps, config.customAppLabels) {
        if (searchQuery.isBlank()) emptyList() else viewModel.search(searchQuery)
    }

    val gridState = rememberLazyGridState()
    val listState = rememberLazyListState()

    val statusPadding = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navPadding = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                palette.surfaceBackground.copy(alpha = drawerCfg.opacity.coerceIn(0.35f, 0.96f))
            )
            .imePadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = statusPadding + 6.dp, bottom = navPadding + 8.dp)
        ) {
            // Top Header: Title + Sort + Studio + Overflow
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Apps",
                    color = palette.textPrimary,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = fontFamily,
                    modifier = Modifier.weight(1f)
                )

                Box {
                    IconButton(onClick = { showSortMenu = true }) {
                        Icon(Icons.Rounded.Sort, "Sort", tint = palette.textPrimary)
                    }
                    DropdownMenu(
                        expanded = showSortMenu,
                        onDismissRequest = { showSortMenu = false }
                    ) {
                        DrawerSortMode.entries.forEach { mode ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = when (mode) {
                                            DrawerSortMode.ALPHABETICAL -> "Alphabetical (A–Z)"
                                            DrawerSortMode.USAGE -> "Most Used"
                                            DrawerSortMode.RECENT -> "Recently Used"
                                            DrawerSortMode.INSTALL_DATE -> "Install Date"
                                            DrawerSortMode.COLOR -> "Icon Color"
                                        }
                                    )
                                },
                                onClick = {
                                    showSortMenu = false
                                    viewModel.updateDrawer { it.copy(sortMode = mode) }
                                }
                            )
                        }
                    }
                }

                IconButton(onClick = { viewModel.openStudio() }) {
                    Icon(Icons.Rounded.Settings, "Customization Studio", tint = palette.textPrimary)
                }

                Box {
                    IconButton(onClick = { showMenu = true }) {
                        Icon(Icons.Rounded.MoreVert, "More", tint = palette.textPrimary)
                    }
                    DropdownMenu(
                        expanded = showMenu,
                        onDismissRequest = { showMenu = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("Hidden Apps (${config.hiddenApps.size})") },
                            onClick = {
                                showMenu = false
                                showHiddenAppsDialog = true
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Add Custom Category") },
                            onClick = {
                                showMenu = false
                                showNewCategoryDialog = true
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Close Drawer") },
                            onClick = {
                                showMenu = false
                                viewModel.closeDrawer()
                            }
                        )
                    }
                }
            }

            // Thumb-reachability top spacer
            if (drawerCfg.moveIconsDown && searchQuery.isBlank()) {
                Spacer(modifier = Modifier.height(64.dp))
            }

            // Main Content Area (Search Results OR Drawer Layout)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                if (searchQuery.isNotBlank()) {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(searchResults) { item ->
                            when (item) {
                                is SearchResultItem.MathResult -> {
                                    LiquidGlassSurface(
                                        palette = palette,
                                        cornerRadius = 18.dp,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(16.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(Icons.Rounded.Calculate, null, tint = palette.accent)
                                            Spacer(modifier = Modifier.width(12.dp))
                                            Column {
                                                Text(
                                                    text = item.expression,
                                                    color = palette.textSecondary,
                                                    fontSize = 12.sp
                                                )
                                                Text(
                                                    text = "= ${item.formattedResult}",
                                                    color = palette.textPrimary,
                                                    fontSize = 20.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    }
                                }

                                is SearchResultItem.AppMatch -> {
                                    val app = state.appByKey[item.candidate.key]
                                    if (app != null) {
                                        AppListRow(
                                            app = app,
                                            displayLabel = item.candidate.label,
                                            palette = palette,
                                            badgeCount = state.badges[app.packageName] ?: 0,
                                            viewModel = viewModel,
                                            fontFamily = fontFamily,
                                            onClick = { viewModel.launchApp(app) },
                                            onLongClick = { selectedAppForMenu = app }
                                        )
                                    }
                                }
                            }
                        }

                        item {
                            LiquidGlassSurface(
                                palette = palette,
                                cornerRadius = 16.dp,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { viewModel.openWebSearch(context, searchQuery) }
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Rounded.Public, null, tint = palette.accent)
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(
                                        text = "Search web for \"$searchQuery\"",
                                        color = palette.textPrimary,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }
                        }
                    }
                } else {
                    Row(modifier = Modifier.fillMaxSize()) {
                        if (drawerCfg.showCategories &&
                            drawerCfg.barPosition == CategoryBarPosition.LEFT &&
                            searchQuery.isBlank()
                        ) {
                            DrawerCategoryRail(
                                categories = allCategories,
                                selectedId = selectedCategoryId,
                                showLabels = drawerCfg.showCategoryLabels,
                                palette = palette,
                                onSelect = { selectedCategoryId = it }
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            // Recently Used Strip inside Drawer
                            if (recentApps.isNotEmpty() && selectedCategoryId == "all") {
                                Text(
                                    text = "Recent",
                                    color = palette.textSecondary,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 2.dp)
                                )
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceEvenly
                                ) {
                                    recentApps.forEach { app ->
                                        ArgonAppIcon(
                                            label = config.customAppLabels[app.key] ?: app.label,
                                            bitmap = viewModel.getAppIcon(app),
                                            palette = palette,
                                            iconSize = 42.dp,
                                            iconShape = config.theme.iconShape,
                                            iconCornerRadiusDp = config.theme.iconCornerRadiusDp,
                                            showLabel = false,
                                            fontFamily = fontFamily,
                                            fontScale = config.theme.fontScale,
                                            badgeCount = state.badges[app.packageName] ?: 0,
                                            onClick = { viewModel.launchApp(app) },
                                            onLongClick = { selectedAppForMenu = app }
                                        )
                                    }
                                }
                            }

                            // Custom Drawer Folders Row
                            if (categoryFolders.isNotEmpty()) {
                                LazyRow(
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    items(categoryFolders, key = { it.id }) { folder ->
                                        val previews = folder.componentKeys.take(4).map { key ->
                                            state.appByKey[key]?.let { viewModel.getAppIcon(it) }
                                        }
                                        ArgonFolderIcon(
                                            name = folder.name,
                                            previewBitmaps = previews,
                                            palette = palette,
                                            iconSize = drawerCfg.iconSizeDp.dp,
                                            iconCornerRadiusDp = config.theme.iconCornerRadiusDp,
                                            showLabel = true,
                                            fontFamily = fontFamily,
                                            fontScale = config.theme.fontScale,
                                            onClick = { openDrawerFolder = folder },
                                            onLongClick = { viewModel.deleteDrawerFolder(folder.id) }
                                        )
                                    }
                                }
                            }

                            when (drawerCfg.layout) {
                                DrawerLayoutType.GRID -> {
                                    LazyVerticalGrid(
                                        state = gridState,
                                        columns = GridCells.Fixed(drawerCfg.columns.coerceIn(3, 7)),
                                        contentPadding = PaddingValues(
                                            horizontal = 12.dp,
                                            vertical = 8.dp
                                        ),
                                        horizontalArrangement = Arrangement.spacedBy(drawerCfg.itemSpacingDp.dp),
                                        verticalArrangement = Arrangement.spacedBy(drawerCfg.itemSpacingDp.dp),
                                        modifier = Modifier.fillMaxSize()
                                    ) {
                                        items(visibleApps, key = { it.key }) { app ->
                                            ArgonAppIcon(
                                                label = config.customAppLabels[app.key] ?: app.label,
                                                bitmap = viewModel.getAppIcon(app),
                                                palette = palette,
                                                iconSize = drawerCfg.iconSizeDp.dp,
                                                iconShape = config.theme.iconShape,
                                                iconCornerRadiusDp = config.theme.iconCornerRadiusDp,
                                                showLabel = drawerCfg.showLabels,
                                                fontFamily = fontFamily,
                                                fontScale = config.theme.fontScale,
                                                badgeCount = state.badges[app.packageName] ?: 0,
                                                iconGlass = config.theme.iconGlass,
                                                onClick = { viewModel.launchApp(app) },
                                                onLongClick = { selectedAppForMenu = app }
                                            )
                                        }
                                    }
                                }

                                DrawerLayoutType.LIST -> {
                                    LazyColumn(
                                        state = listState,
                                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                                        verticalArrangement = Arrangement.spacedBy(drawerCfg.itemSpacingDp.dp),
                                        modifier = Modifier.fillMaxSize()
                                    ) {
                                        items(visibleApps, key = { it.key }) { app ->
                                            AppListRow(
                                                app = app,
                                                displayLabel = config.customAppLabels[app.key] ?: app.label,
                                                palette = palette,
                                                badgeCount = state.badges[app.packageName] ?: 0,
                                                viewModel = viewModel,
                                                fontFamily = fontFamily,
                                                onClick = { viewModel.launchApp(app) },
                                                onLongClick = { selectedAppForMenu = app }
                                            )
                                        }
                                    }
                                }

                                DrawerLayoutType.PAGED -> {
                                    val cols = drawerCfg.columns.coerceIn(3, 7)
                                    val pageSize = cols * 5
                                    val chunked = visibleApps.chunked(pageSize).ifEmpty { listOf(emptyList()) }
                                    val pagerState = rememberPagerState(pageCount = { chunked.size })
                                    HorizontalPager(
                                        state = pagerState,
                                        modifier = Modifier.fillMaxSize()
                                    ) { pageIdx ->
                                        val pageApps = chunked[pageIdx]
                                        LazyVerticalGrid(
                                            columns = GridCells.Fixed(cols),
                                            contentPadding = PaddingValues(14.dp),
                                            horizontalArrangement = Arrangement.spacedBy(drawerCfg.itemSpacingDp.dp),
                                            verticalArrangement = Arrangement.spacedBy(drawerCfg.itemSpacingDp.dp),
                                            modifier = Modifier.fillMaxSize()
                                        ) {
                                            items(pageApps, key = { it.key }) { app ->
                                                ArgonAppIcon(
                                                    label = config.customAppLabels[app.key] ?: app.label,
                                                    bitmap = viewModel.getAppIcon(app),
                                                    palette = palette,
                                                    iconSize = drawerCfg.iconSizeDp.dp,
                                                    iconShape = config.theme.iconShape,
                                                    iconCornerRadiusDp = config.theme.iconCornerRadiusDp,
                                                    showLabel = drawerCfg.showLabels,
                                                    fontFamily = fontFamily,
                                                    fontScale = config.theme.fontScale,
                                                    badgeCount = state.badges[app.packageName] ?: 0,
                                                    onClick = { viewModel.launchApp(app) },
                                                    onLongClick = { selectedAppForMenu = app }
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Alphabetical A-Z Index Strip
                        if (drawerCfg.showIndexStrip &&
                            drawerCfg.sortMode == DrawerSortMode.ALPHABETICAL &&
                            drawerCfg.layout != DrawerLayoutType.PAGED
                        ) {
                            AlphabetIndexStrip(
                                palette = palette,
                                onSelectLetter = { letter ->
                                    val idx = visibleApps.indexOfFirst { app ->
                                        val name = (config.customAppLabels[app.key] ?: app.label).uppercase()
                                        if (letter == '#') name.firstOrNull()?.isLetter() != true
                                        else name.startsWith(letter)
                                    }
                                    if (idx >= 0) {
                                        scope.launch {
                                            if (drawerCfg.layout == DrawerLayoutType.GRID) {
                                                gridState.scrollToItem(idx)
                                            } else {
                                                listState.scrollToItem(idx)
                                            }
                                        }
                                    }
                                }
                            )
                        }

                        if (drawerCfg.showCategories &&
                            drawerCfg.barPosition == CategoryBarPosition.RIGHT &&
                            searchQuery.isBlank()
                        ) {
                            DrawerCategoryRail(
                                categories = allCategories,
                                selectedId = selectedCategoryId,
                                showLabels = drawerCfg.showCategoryLabels,
                                palette = palette,
                                onSelect = { selectedCategoryId = it }
                            )
                        }
                    }
                }
            }

            // Floating Bottom Liquid Glass Category Bar (Drawer-inspired)
            if (drawerCfg.showCategories &&
                drawerCfg.barPosition == CategoryBarPosition.BOTTOM &&
                searchQuery.isBlank()
            ) {
                LiquidGlassSurface(
                    palette = palette,
                    cornerRadius = 24.dp,
                    blurRadiusDp = drawerCfg.blurIntensity,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp)
                ) {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        items(allCategories, key = { it.id }) { cat ->
                            val selected = selectedCategoryId == cat.id
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(
                                        if (selected) palette.accent.copy(alpha = 0.22f)
                                        else Color.Transparent
                                    )
                                    .clickable { selectedCategoryId = cat.id }
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Icon(
                                    imageVector = categoryIcon(cat.iconName),
                                    contentDescription = cat.name,
                                    tint = if (selected) palette.accent else palette.textSecondary,
                                    modifier = Modifier.size(18.dp)
                                )
                                if (drawerCfg.showCategoryLabels) {
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = cat.name,
                                        color = if (selected) palette.accent else palette.textSecondary,
                                        fontSize = 10.sp,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Bottom-Anchored Liquid Glass Search Bar
            if (drawerCfg.showSearchBar) {
                LiquidGlassSurface(
                    palette = palette,
                    cornerRadius = config.theme.surfaceCornerRadiusDp.dp,
                    blurRadiusDp = drawerCfg.blurIntensity,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                        .height(50.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = "Search",
                            tint = palette.accent,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Box(modifier = Modifier.weight(1f)) {
                            if (searchQuery.isEmpty()) {
                                Text(
                                    text = "Search apps, math (e.g. 24*7)...",
                                    color = palette.textSecondary,
                                    fontSize = 14.sp,
                                    fontFamily = fontFamily
                                )
                            }
                            BasicTextField(
                                value = searchQuery,
                                onValueChange = { searchQuery = it },
                                singleLine = true,
                                textStyle = TextStyle(
                                    color = palette.textPrimary,
                                    fontSize = 14.sp,
                                    fontFamily = fontFamily
                                ),
                                cursorBrush = SolidColor(palette.accent),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .focusRequester(focusRequester)
                            )
                        }
                        if (searchQuery.isNotEmpty()) {
                            IconButton(
                                onClick = { searchQuery = "" },
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(Icons.Rounded.Close, "Clear", tint = palette.textSecondary)
                            }
                        }
                    }
                }
            }
        }
    }

    // Drawer Folder Popup
    openDrawerFolder?.let { folder ->
        AlertDialog(
            onDismissRequest = { openDrawerFolder = null },
            title = { Text(folder.name) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    val folderApps = folder.componentKeys.mapNotNull { state.appByKey[it] }
                    folderApps.forEach { app ->
                        AppListRow(
                            app = app,
                            displayLabel = config.customAppLabels[app.key] ?: app.label,
                            palette = palette,
                            badgeCount = state.badges[app.packageName] ?: 0,
                            viewModel = viewModel,
                            fontFamily = fontFamily,
                            onClick = {
                                openDrawerFolder = null
                                viewModel.launchApp(app)
                            },
                            onLongClick = {}
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { openDrawerFolder = null }) { Text("Close") }
            }
        )
    }

    // App Context Bottom Sheet
    selectedAppForMenu?.let { app ->
        ModalBottomSheet(
            onDismissRequest = { selectedAppForMenu = null },
            containerColor = palette.surfaceBackground
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = config.customAppLabels[app.key] ?: app.label,
                    color = palette.textPrimary,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = app.packageName,
                    color = palette.textSecondary,
                    fontSize = 12.sp
                )
                Spacer(modifier = Modifier.height(14.dp))
                DrawerActionRow(Icons.Rounded.Home, "Pin to Home Screen", palette) {
                    selectedAppForMenu = null
                    viewModel.pinAppToHome(app.key)
                    viewModel.closeDrawer()
                }
                DrawerActionRow(Icons.Rounded.Add, "Pin to Dock", palette) {
                    selectedAppForMenu = null
                    viewModel.pinAppToDock(app.key)
                }
                DrawerActionRow(Icons.Rounded.Edit, "Rename App", palette) {
                    selectedAppForMenu = null
                    renameAppTarget = app
                }
                DrawerActionRow(Icons.Rounded.Folder, "Move to Category", palette) {
                    selectedAppForMenu = null
                    categoryAssignTarget = app
                }
                DrawerActionRow(Icons.Rounded.Folder, "Create Drawer Folder", palette) {
                    selectedAppForMenu = null
                    folderCreateTarget = app
                }
                DrawerActionRow(Icons.Rounded.VisibilityOff, "Hide App", palette) {
                    selectedAppForMenu = null
                    viewModel.toggleHiddenApp(app.key)
                }
                DrawerActionRow(Icons.Rounded.Info, "App Info", palette) {
                    selectedAppForMenu = null
                    viewModel.openAppInfo(app)
                }
                DrawerActionRow(Icons.Rounded.Delete, "Uninstall", palette) {
                    selectedAppForMenu = null
                    viewModel.requestUninstall(app)
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    // Hidden Apps Manager Dialog
    if (showHiddenAppsDialog) {
        val hiddenEntries = state.apps.filter { it.key in config.hiddenApps }
        AlertDialog(
            onDismissRequest = { showHiddenAppsDialog = false },
            title = { Text("Hidden Apps") },
            text = {
                if (hiddenEntries.isEmpty()) {
                    Text("No hidden apps.")
                } else {
                    LazyColumn(modifier = Modifier.height(260.dp)) {
                        items(hiddenEntries, key = { it.key }) { app ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { viewModel.toggleHiddenApp(app.key) }
                                    .padding(vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(app.label, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text("Unhide", color = palette.accent, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showHiddenAppsDialog = false }) { Text("Done") }
            }
        )
    }

    // Add Custom Category Dialog
    if (showNewCategoryDialog) {
        var name by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showNewCategoryDialog = false },
            title = { Text("New Category") },
            text = {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Category Name") },
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.addCustomCategory(name)
                    showNewCategoryDialog = false
                }) { Text("Create") }
            },
            dismissButton = {
                TextButton(onClick = { showNewCategoryDialog = false }) { Text("Cancel") }
            }
        )
    }

    // Rename App Dialog
    renameAppTarget?.let { app ->
        var label by remember(app.key) {
            mutableStateOf(config.customAppLabels[app.key] ?: app.label)
        }
        AlertDialog(
            onDismissRequest = { renameAppTarget = null },
            title = { Text("Rename App") },
            text = {
                OutlinedTextField(
                    value = label,
                    onValueChange = { label = it },
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.setCustomAppLabel(app.key, label)
                    renameAppTarget = null
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = {
                    viewModel.setCustomAppLabel(app.key, null)
                    renameAppTarget = null
                }) { Text("Reset") }
            }
        )
    }

    // Assign Category Dialog
    categoryAssignTarget?.let { app ->
        AlertDialog(
            onDismissRequest = { categoryAssignTarget = null },
            title = { Text("Move to Category") },
            text = {
                LazyColumn(modifier = Modifier.height(260.dp)) {
                    items(allCategories.filter { it.id != "all" }) { cat ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    viewModel.assignAppCategory(app.key, cat.id)
                                    categoryAssignTarget = null
                                }
                                .padding(vertical = 10.dp)
                        ) {
                            Text(cat.name)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { categoryAssignTarget = null }) { Text("Cancel") }
            }
        )
    }

    // Create Drawer Folder Dialog
    folderCreateTarget?.let { app ->
        var folderName by remember { mutableStateOf("New Folder") }
        AlertDialog(
            onDismissRequest = { folderCreateTarget = null },
            title = { Text("Create Drawer Folder") },
            text = {
                OutlinedTextField(
                    value = folderName,
                    onValueChange = { folderName = it },
                    label = { Text("Folder Name") },
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    val targetCat = if (selectedCategoryId == "all") {
                        config.appCategoryOverrides[app.key] ?: app.defaultCategoryId
                    } else selectedCategoryId
                    viewModel.createDrawerFolder(folderName, targetCat, app.key)
                    folderCreateTarget = null
                }) { Text("Create") }
            },
            dismissButton = {
                TextButton(onClick = { folderCreateTarget = null }) { Text("Cancel") }
            }
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun AppListRow(
    app: AppEntry,
    displayLabel: String,
    palette: ArgonResolvedPalette,
    badgeCount: Int,
    viewModel: LauncherViewModel,
    fontFamily: androidx.compose.ui.text.font.FontFamily,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    val bmp = viewModel.getAppIcon(app)
    LiquidGlassSurface(
        palette = palette,
        cornerRadius = 16.dp,
        modifier = Modifier
            .fillMaxWidth()
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(palette.glassTint.copy(alpha = 0.25f)),
                contentAlignment = Alignment.Center
            ) {
                if (bmp != null) {
                    Image(
                        bitmap = bmp,
                        contentDescription = displayLabel,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = displayLabel,
                    color = palette.textPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    fontFamily = fontFamily,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = app.packageName,
                    color = palette.textSecondary,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (badgeCount > 0) {
                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .clip(CircleShape)
                        .background(palette.accent),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = badgeCount.toString(),
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun AlphabetIndexStrip(
    palette: ArgonResolvedPalette,
    onSelectLetter: (Char) -> Unit
) {
    val letters = remember { ('A'..'Z').toList() + '#' }
    Column(
        modifier = Modifier
            .fillMaxHeight()
            .width(22.dp)
            .padding(vertical = 8.dp)
            .pointerInput(Unit) {
                detectVerticalDragGestures { change, _ ->
                    change.consume()
                    val y = change.position.y.coerceIn(0f, size.height.toFloat())
                    val idx = ((y / size.height) * letters.size).toInt().coerceIn(0, letters.lastIndex)
                    onSelectLetter(letters[idx])
                }
            },
        verticalArrangement = Arrangement.SpaceEvenly,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        letters.forEach { letter ->
            Text(
                text = letter.toString(),
                color = palette.textSecondary,
                fontSize = 9.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.clickable { onSelectLetter(letter) }
            )
        }
    }
}

@Composable
private fun DrawerActionRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    palette: ArgonResolvedPalette,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, tint = palette.accent, modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.width(12.dp))
        Text(label, color = palette.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun DrawerCategoryRail(
    categories: List<DrawerCategory>,
    selectedId: String,
    showLabels: Boolean,
    palette: ArgonResolvedPalette,
    onSelect: (String) -> Unit
) {
    LiquidGlassSurface(
        palette = palette,
        cornerRadius = 22.dp,
        modifier = Modifier
            .fillMaxHeight()
            .width(if (showLabels) 72.dp else 52.dp)
            .padding(horizontal = 6.dp, vertical = 8.dp)
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            items(categories, key = { it.id }) { cat ->
                val selected = selectedId == cat.id
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            if (selected) palette.accent.copy(alpha = 0.22f)
                            else Color.Transparent
                        )
                        .clickable { onSelect(cat.id) }
                        .padding(vertical = 8.dp, horizontal = 2.dp)
                ) {
                    Icon(
                        imageVector = categoryIcon(cat.iconName),
                        contentDescription = cat.name,
                        tint = if (selected) palette.accent else palette.textSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                    if (showLabels) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = cat.name,
                            color = if (selected) palette.accent else palette.textSecondary,
                            fontSize = 8.5f.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

private fun categoryIcon(iconName: String): androidx.compose.ui.graphics.vector.ImageVector {
    return when (iconName) {
        "Apps" -> Icons.Rounded.Apps
        "Chat" -> Icons.Rounded.Chat
        "Public" -> Icons.Rounded.Public
        "Group" -> Icons.Rounded.Group
        "PlayCircle" -> Icons.Rounded.PlayCircle
        "SportsEsports" -> Icons.Rounded.SportsEsports
        "Work" -> Icons.Rounded.Work
        "AccountBalance" -> Icons.Rounded.AccountBalance
        "ShoppingBag" -> Icons.Rounded.ShoppingBag
        "Build" -> Icons.Rounded.Build
        "Settings" -> Icons.Rounded.Settings
        else -> Icons.Rounded.Folder
    }
}
