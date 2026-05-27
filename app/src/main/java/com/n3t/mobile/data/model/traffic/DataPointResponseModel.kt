package com.n3t.mobile.data.model.traffic

import com.google.gson.annotations.SerializedName
import com.n3t.mobile.data.model.speed.SpeedResponseModel

/** Mo ta vai tro cua DataPointResponseModel trong module hien tai. */
data class DataPointResponseModel(
	@SerializedName("currentRoadName") val currentRoadName: String?,
	@SerializedName("speedPoints") val speedPoints: SpeedResponseModel,
	@SerializedName("trafficPoints") val trafficPoints: List<TrafficPointResponseModel>?,
)

