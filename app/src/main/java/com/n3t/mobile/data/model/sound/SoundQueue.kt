package com.n3t.mobile.data.model.sound

/** Phan tu hang doi am thanh canh bao, giup phat lan luot theo thoi diem tao. */
data class SoundQueue(
    val id: Int? = null,
    val soundType: SoundType,
    val sound: Int,
    val timestamp: Long,
)

