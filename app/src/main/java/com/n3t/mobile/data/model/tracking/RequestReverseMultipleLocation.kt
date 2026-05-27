package com.n3t.mobile.data.model.tracking

import com.google.gson.annotations.SerializedName

/** Mo ta vai tro cua RequestReverseMultipleLocation trong module hien tai. */
data class RequestReverseMultipleLocation(
	@SerializedName("points") var points: List<Map<String, Double>>,
)

