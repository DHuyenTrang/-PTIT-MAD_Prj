package com.n3t.mobile.data.model.license_plate

/** Mo ta vai tro cua TrafficNews trong module hien tai. */
data class TrafficNews(
    val avatar: Int,
    val name: String,
    val time: String,
    val title: String,
    val link: String,
    val img1: Int,
    val img2: Int,
    val img3: Int,
    val likeCount: Int,
    val chatCount: Int,
)

