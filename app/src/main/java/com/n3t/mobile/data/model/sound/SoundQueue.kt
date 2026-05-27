package com.n3t.mobile.data.model.sound

/** Mo ta vai tro cua SoundQueue trong module hien tai. */
data class SoundQueue(
    val id: Int? = null,
    val soundType: SoundType,
    val sound: Int,
    val timestamp: Long,
)

