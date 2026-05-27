package com.n3t.mobile.data.model.tracking

import com.google.gson.annotations.SerializedName

/** Mo ta vai tro cua ResponseReverseMultipleLocation trong module hien tai. */
data class ResponseReverseMultipleLocation(
	@SerializedName("data") var data: List<TrackingHistoryLocationName>,
)

