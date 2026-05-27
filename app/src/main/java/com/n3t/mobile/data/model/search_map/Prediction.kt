package com.n3t.mobile.data.model.search_map

import com.google.gson.annotations.SerializedName

/** Mo ta vai tro cua Prediction trong module hien tai. */
data class Prediction(
    @SerializedName("description") val description: String,
    @SerializedName("place_id") val placeId: String,
    @SerializedName("reference") val reference: String,
    @SerializedName("structured_formatting") val structuredFormatting: StructuredFormatting,
)

