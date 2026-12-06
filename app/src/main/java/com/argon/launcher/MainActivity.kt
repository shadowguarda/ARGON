package com.argon.launcher

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProviderInfo
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.argon.launcher.ui.LauncherViewModel
import com.argon.launcher.ui.drawer.AppDrawerScreen
import com.argon.launcher.ui.home.HomeScreen
import com.argon.launcher.ui.studio.CustomizationStudioScreen
import kotlin.math.roundToInt

class MainActivity : ComponentActivity() {

    private val graph: AppGraph by lazy { (application as ArgonApp).graph }
    private val viewModel: LauncherViewModel by viewModels { LauncherViewModel.Factory(graph) }

    private var pendingWidgetProvider: AppWidgetProviderInfo? = null
    private var pendingWidgetPageIndex: Int = 0
    private var pendingWidgetId: Int = -1

    private val bindWidgetLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val provider = pendingWidgetProvider
        val widgetId = pendingWidgetId
        val pageIdx = pendingWidgetPageIndex
        pendingWidgetProvider = null
        pendingWidgetId = -1

        if (result.resultCode == RESULT_OK && provider != null && widgetId != -1) {
            viewModel.addWidgetToHome(widgetId, provider, pageIdx)
        } else if (widgetId != -1) {
            graph.widgetHost.deleteAppWidgetId(widgetId)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        setContent {
            val state by viewModel.uiState.collectAsStateWithLifecycle()
            val palette = remember(state.config.theme) {
                viewModel.resolvePalette(this, state.config.theme)
            }
            val colorScheme = if (palette.isDark) {
                darkColorScheme(primary = palette.accent, background = palette.surfaceBackground)
            } else {
                lightColorScheme(primary = palette.accent, background = palette.surfaceBackground)
            }

            val animDuration = (260f / state.config.theme.animationSpeed.coerceIn(0.4f, 2f)).roundToInt()

            BackHandler(
                enabled = state.isDrawerOpen ||
                    state.isStudioOpen ||
                    state.openFolderId != null ||
                    state.editingWidgetId != null
            ) {
                when {
                    state.editingWidgetId != null -> viewModel.setEditingWidget(null)
                    state.openFolderId != null -> viewModel.openFolder(null)
                    state.isStudioOpen -> viewModel.closeStudio()
                    state.isDrawerOpen -> viewModel.closeDrawer()
                }
            }

            MaterialTheme(colorScheme = colorScheme) {
                Box(modifier = Modifier.fillMaxSize()) {
                    HomeScreen(
                        state = state,
                        palette = palette,
                        widgetHost = graph.widgetHost,
                        viewModel = viewModel,
                        onPickWidget = { provider, pageIndex ->
                            requestAddWidget(provider, pageIndex)
                        }
                    )

                    AnimatedVisibility(
                        visible = state.isDrawerOpen,
                        enter = slideInVertically(
                            initialOffsetY = { it / 3 },
                            animationSpec = tween(animDuration)
                        ) + fadeIn(tween(animDuration)),
                        exit = slideOutVertically(
                            targetOffsetY = { it / 3 },
                            animationSpec = tween(animDuration)
                        ) + fadeOut(tween(animDuration))
                    ) {
                        AppDrawerScreen(
                            state = state,
                            palette = palette,
                            viewModel = viewModel
                        )
                    }

                    AnimatedVisibility(
                        visible = state.isStudioOpen,
                        enter = fadeIn(tween(animDuration)),
                        exit = fadeOut(tween(animDuration))
                    ) {
                        CustomizationStudioScreen(
                            state = state,
                            palette = palette,
                            viewModel = viewModel
                        )
                    }
                }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        graph.widgetHost.startListening()
    }

    override fun onStop() {
        super.onStop()
        graph.widgetHost.stopListening()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        if (intent.action == Intent.ACTION_MAIN) {
            viewModel.closeDrawer()
            viewModel.closeStudio()
            viewModel.openFolder(null)
            viewModel.setEditingWidget(null)
        }
    }

    private fun requestAddWidget(provider: AppWidgetProviderInfo, pageIndex: Int) {
        val widgetId = graph.widgetHost.allocateAppWidgetId()
        val allowed = graph.widgetHost.bindAppWidgetIdIfAllowed(widgetId, provider)
        if (allowed) {
            viewModel.addWidgetToHome(widgetId, provider, pageIndex)
        } else {
            pendingWidgetProvider = provider
            pendingWidgetPageIndex = pageIndex
            pendingWidgetId = widgetId
            val bindIntent = Intent(AppWidgetManager.ACTION_APPWIDGET_BIND).apply {
                putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId)
                putExtra(AppWidgetManager.EXTRA_APPWIDGET_PROVIDER, provider.provider)
            }
            bindWidgetLauncher.launch(bindIntent)
        }
    }
}
