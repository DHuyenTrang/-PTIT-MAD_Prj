package com.n3t.mobile.core.widgets

enum class GofaCellBorderType(val value: Int) {
    All(0), TOP(1), BOTTOM(2), NONE(3);

    companion object {
        fun from(value: Int): GofaCellBorderType {
            return entries.firstOrNull { it.value == value } ?: All
        }
    }
}

fun getBorderType(position: Int, size: Int): GofaCellBorderType {
    if (size == 1) return GofaCellBorderType.All
    return when (position) {
        0 -> GofaCellBorderType.TOP
        size - 1 -> GofaCellBorderType.BOTTOM
        else -> GofaCellBorderType.NONE
    }
}
