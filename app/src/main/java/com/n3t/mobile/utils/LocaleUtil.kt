package com.n3t.mobile.utils

import android.content.Context
import android.content.res.Configuration
import java.util.Locale

/** Mo ta vai tro cua LocaleUtil trong module hien tai. */
object LocaleUtil {
    /** Xu ly nghiep vu cua ham setLocale. */
    fun setLocale(c: Context, language: String) = updateResources(c, language)

    /** Xu ly nghiep vu cua ham updateResources. */
    private fun updateResources(context: Context, language: String) {
        context.resources.apply {
            val locale = Locale(language)
            val config = Configuration(configuration)

            context.createConfigurationContext(configuration)
            Locale.setDefault(locale)
            config.setLocale(locale)
            context.resources.updateConfiguration(config, displayMetrics)
        }
    }
}

