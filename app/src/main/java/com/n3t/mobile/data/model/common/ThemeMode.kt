package com.n3t.mobile.data.model.common

import androidx.appcompat.app.AppCompatDelegate
import com.n3t.mobile.R

/** Mo ta vai tro cua ThemeMode trong module hien tai. */
enum class ThemeMode {
    SYSTEM, LIGHT, DARK
}

/** Xu ly nghiep vu cua ham ThemeMode. */
fun ThemeMode.getTheme() : Int {
    return when (this) {
        ThemeMode.LIGHT -> AppCompatDelegate.MODE_NIGHT_NO
        ThemeMode.DARK -> AppCompatDelegate.MODE_NIGHT_YES
        ThemeMode.SYSTEM -> AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
    }
}

/** Xu ly nghiep vu cua ham ThemeMode. */
fun ThemeMode.getImage(): Int {
    return when (this) {
        ThemeMode.SYSTEM -> R.drawable.ic_theme_auto
        ThemeMode.LIGHT -> R.drawable.ic_theme_light
        ThemeMode.DARK -> R.drawable.ic_theme_dark
    }
}

/** Xu ly nghiep vu cua ham ThemeMode. */
fun ThemeMode.getTitleResource(): Int {
    return when (this) {
        ThemeMode.SYSTEM -> R.string.auto
        ThemeMode.LIGHT -> R.string.light
        ThemeMode.DARK -> R.string.dark
    }
}

/** Xu ly nghiep vu cua ham ThemeMode. */
fun ThemeMode.getDescriptionResource(): Int {
    return when (this) {
        ThemeMode.SYSTEM -> R.string.theme_auto_description
        ThemeMode.LIGHT -> R.string.theme_light_description
        ThemeMode.DARK -> R.string.theme_dark_description
    }
}

