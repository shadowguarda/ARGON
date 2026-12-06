package com.argon.launcher

import android.app.Application

class ArgonApp : Application() {
    val graph: AppGraph by lazy { AppGraph(this) }
}
