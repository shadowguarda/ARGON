package com.argon.launcher

import android.content.Context
import com.argon.launcher.core.data.AppCatalogRepository
import com.argon.launcher.core.data.ConfigRepository
import com.argon.launcher.core.data.IconPackManager
import com.argon.launcher.core.data.WidgetHostManager
import com.argon.launcher.core.search.ArgonSearchEngine

class AppGraph(context: Context) {
    val appContext: Context = context.applicationContext
    val configRepository: ConfigRepository = ConfigRepository(appContext)
    val iconPackManager: IconPackManager = IconPackManager(appContext)
    val appCatalog: AppCatalogRepository = AppCatalogRepository(appContext, iconPackManager)
    val widgetHost: WidgetHostManager = WidgetHostManager(appContext)
    val searchEngine: ArgonSearchEngine = ArgonSearchEngine()
}
