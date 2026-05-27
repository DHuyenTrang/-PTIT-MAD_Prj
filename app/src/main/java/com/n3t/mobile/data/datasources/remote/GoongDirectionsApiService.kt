package com.n3t.mobile.data.datasources.remote

import com.n3t.mobile.data.api.ApiEndPoint
import com.n3t.mobile.data.model.goong.directions.GoongDirectionsResponse
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

/** Mo ta vai tro cua GoongDirectionsApiService trong module hien tai. */
interface GoongDirectionsApiService {

    @GET(ApiEndPoint.GOONG_DIRECTION)
    /** Goi API ben ngoai hoac endpoint backend thong qua ham getDirections. */
    suspend fun getDirections(
        @Query("api_key") apiKey: String,
        @Query("origin") origin: String,
        @Query("destination") destination: String,
        @Query("vehicle") vehicle: String = "car",
        @Query("alternatives") alternatives: Boolean = true,
    ): Response<GoongDirectionsResponse>
}
