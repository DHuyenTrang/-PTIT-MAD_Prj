package com.n3t.mobile.utils

/** Mo ta vai tro cua RoadNameUtils trong module hien tai. */
object RoadNameUtils {
    private val INSTRUCTION_PREFIX_REGEX = "(?i).*\\b(v�o|theo|l�n|v? ph�a|hu?ng|t?i|t?i)\\b\\s+".toRegex()

    /** Xu ly nghiep vu cua ham formatRoadName. */
    fun formatRoadName(rawName: String?): String {
        if (rawName.isNullOrEmpty()) return ""
        var cleanName = rawName.split("\n").firstOrNull() ?: rawName
        cleanName = cleanName.replace(INSTRUCTION_PREFIX_REGEX, "")
        return cleanName.trim().replaceFirstChar { it.uppercase() }
    }
}
