package com.n3t.mobile.utils.location

import android.location.Location
import kotlin.math.roundToInt


/** Mo ta vai tro cua LocationUtils trong module hien tai. */
object LocationUtils {
    // Convert location speed from m/s to km/h
    /** Xu ly nghiep vu cua ham calculateSpeed. */
    fun calculateSpeed(location: Location): Int {
        if(location.speed == null) return 0

        val speed = location.speed!!

        if(speed < 0) return 0

        val speedInKmH = speed * 3.6

        return speedInKmH.roundToInt()
    }
}

