package com.n3t.mobile.utils.extensions

import android.content.res.Resources

/** Xu ly nghiep vu cua ham Int. */
fun Int.dpToPx(): Int {
    return (this * Resources.getSystem().displayMetrics.density + 0.5f).toInt()
}

/** Xu ly nghiep vu cua ham Int. */
fun Int.toKmCount(): String {
    return if (this < 1000) {
        "$this m"
    } else {
        "${this / 1000} km"
    }
}

/** Xu ly nghiep vu cua ham Int. */
fun Int.roundToNearest(value: Int): Int {
    return (Math.round(this / value.toDouble()) * value).toInt()
}

/** Xu ly nghiep vu cua ham Int. */
private fun Int.toHexString(): String {
    return String.format("#%06X", 0xFFFFFF and this)
}
