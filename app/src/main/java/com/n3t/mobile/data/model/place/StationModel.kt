package com.n3t.mobile.data.model.place

import com.n3t.mobile.data.model.bot.OpenAIMessage
import com.google.gson.annotations.SerializedName
/** Mo ta vai tro cua StationModel trong module hien tai. */
data class StationModel (
    @SerializedName("id") val id : Int?,
    @SerializedName("display_name") val displayName : String?,
    @SerializedName("position") val position: List<Double>?,
    @SerializedName("geohash6") val geohash6: String?,
    @SerializedName("poi_type") val poiType: String?,
    @SerializedName("address") val address : String?,
    @SerializedName("start_working_time") val startWorkingTime: String?,
    @SerializedName("end_working_time") val endWorkingTime: String?,
    @SerializedName("off_sunday") val offSunday: Boolean?,
    @SerializedName("extend_data") val extendData: ExtendData?

)
/** Mo ta vai tro cua ExtendData trong module hien tai. */
data class ExtendData(
    @SerializedName("others")
    val others: List<List<String>>,
    @SerializedName("capacity_type")
    val capacityType: Int?
)

/** Mo ta vai tro cua StationProvider trong module hien tai. */
enum class StationProvider(val rawValue: String) {
    CHARGE("charge_station"),
    FUEL("fuel_station"),
    NONE("");

    // H�m tr? v? raw string
    /** Xu ly nghiep vu cua ham getProvider. */
    fun getProvider(): String {
        return rawValue
    }
}
