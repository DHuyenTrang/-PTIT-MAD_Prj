package com.n3t.mobile

import android.app.Application
import com.n3t.mobile.di.appModule
import com.mapbox.common.MapboxOptions
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

/** Mo ta vai tro cua N3TApplication trong module hien tai. */
class N3TApplication : Application() {
    /** Xu ly nghiep vu cua ham onCreate. */
    override fun onCreate() {
        super.onCreate()

        // Init Mapbox
        MapboxOptions.accessToken = BuildConfig.MAPBOX_ACCESS_TOKEN

        // Init Koin DI
        startKoin {
            androidContext(this@N3TApplication)
            modules(appModule)
        }
    }
}
