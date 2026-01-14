package com.oktav.cuanku

import android.app.Application
import com.google.android.material.color.DynamicColors

class CuanKuApp : Application() {
    override fun onCreate() {
        super.onCreate()
        DynamicColors.applyToActivitiesIfAvailable(this)
    }
}
