package com.n3t.mobile.data.datasources.remote

import com.n3t.mobile.data.api.ApiEndPoint
import com.n3t.mobile.data.model.google.places.GoongAutocompleteResponse
import com.n3t.mobile.data.model.google.places.GoongPlaceDetailsResponse
import com.n3t.mobile.data.model.goong.directions.GoongDirectionsResponse
import com.n3t.mobile.data.model.goong.geocode.GoongGeocodeStreetResponse
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

/** Mo ta vai tro cua GoongApiService trong module hien tai. */
interface GoongApiService {
    @GET(ApiEndPoint.GOONG_AUTOCOMPLETE)
    /** Goi API ben ngoai hoac endpoint backend thong qua ham autocomplete. */
    suspend fun autocomplete(
        @Query("api_key") apiKey: String,
        @Query("input") input: String,
        @Query("location") location: String? = null,
        @Query("limit") limit: Int? = null,
        @Query("radius") radius: Int? = null,
        @Query("more_compound") moreCompound: Boolean? = true,
        @Query("has_deprecated_administrative_unit") hasDeprecatedAdminUnit: Boolean? = true,
    ): Response<GoongAutocompleteResponse>

    @GET(ApiEndPoint.GOONG_DETAIL)
    /** Goi API ben ngoai hoac endpoint backend thong qua ham getPlaceDetails. */
    suspend fun getPlaceDetails(
        @Query("api_key") apiKey: String,
        @Query("place_id") placeId: String,
        @Query("has_deprecated_administrative_unit") hasDeprecatedAdminUnit: Boolean? = true,
    ): Response<GoongPlaceDetailsResponse>

    @GET(ApiEndPoint.GOONG_DIRECTION)
    /** Goi API ben ngoai hoac endpoint backend thong qua ham getDirections. */
    suspend fun getDirections(
        @Query("api_key") apiKey: String,
        @Query("origin") origin: String,
        @Query("destination") destination: String,
        @Query("vehicle") vehicle: String = "car",
        @Query("alternatives") alternatives: Boolean = true,
    ): Response<GoongDirectionsResponse>

    @GET(ApiEndPoint.GOONG_GEOCODE_STREET)
    /** Goi API ben ngoai hoac endpoint backend thong qua ham getGeocodeStreet. */
    suspend fun getGeocodeStreet(
        @Query("api_key") apiKey: String,
        @Query("latlng") latlng: String,
        @Query("has_deprecated_administrative_unit") hasDeprecatedAdminUnit: Boolean? = true,
    ): Response<GoongGeocodeStreetResponse>
}
