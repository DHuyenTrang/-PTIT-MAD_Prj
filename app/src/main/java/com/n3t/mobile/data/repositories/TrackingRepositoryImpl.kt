package com.n3t.mobile.data.repositories

import com.n3t.mobile.BuildConfig
import com.n3t.mobile.core.services.NetworkService
import com.n3t.mobile.data.api.HandleApiResponse
import com.n3t.mobile.data.datasources.remote.GoongApiService
import com.n3t.mobile.data.datasources.remote.N3TApiService
import com.n3t.mobile.data.model.api_util.Either
import com.n3t.mobile.data.model.api_util.ErrorType
import com.n3t.mobile.data.model.api_util.Failure
import com.n3t.mobile.data.model.api_util.toGofaApiResponseFail
import com.n3t.mobile.data.model.tracking.RequestReverseMultipleLocation
import com.n3t.mobile.data.model.tracking.RequestTrackingMovementModel
import com.n3t.mobile.data.model.tracking.RequestTrackingMovementModelV2
import com.n3t.mobile.data.model.tracking.TrackingHistoryInformation
import com.n3t.mobile.data.model.tracking.TrackingHistoryLocationName
import com.google.gson.JsonElement
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.withContext

/** Mo ta vai tro cua TrackingRepositoryImpl trong module hien tai. */
class TrackingRepositoryImpl(
    private val remoteDataSource: N3TApiService,
    private val goongApiService: GoongApiService,
    private val networkService: NetworkService,
) : TrackingRepository {
    /** Xu ly nghiep vu cua ham trackingMovement. */
    override suspend fun trackingMovement(body: RequestTrackingMovementModel): Either<Failure, JsonElement?> = withContext(
        Dispatchers.IO) {
        HandleApiResponse.whenInternetError(networkService)?.let {
            return@withContext it
        }

        try {
            val response = remoteDataSource.trackingMovement(body).execute()

            if (response.isSuccessful) {
                return@withContext Either.success(response.body())
            }

            val responseFail = response.toGofaApiResponseFail()
            return@withContext Either.failure(
                Failure(
                    ErrorType.SERVER_RESPONSE_ERROR,
                    responseFail?.message,
                    responseFail?.code
                )
            )
        } catch (e: Exception) {
            return@withContext Either.failure(
                Failure(
                    ErrorType.SERVER_ERROR,
                    e.message
                )
            )
        }
    }

    /** Xu ly nghiep vu cua ham trackingMovementV2. */
    override suspend fun trackingMovementV2(body: RequestTrackingMovementModelV2): Either<Failure, JsonElement?> = withContext(
        Dispatchers.IO) {
        HandleApiResponse.whenInternetError(networkService)?.let {
            return@withContext it
        }

        try {
            val response = remoteDataSource.trackingMovementV2(body).execute()

            if (response.isSuccessful) {
                return@withContext Either.success(response.body())
            }

            val responseFail = response.toGofaApiResponseFail()
            return@withContext Either.failure(
                Failure(
                    ErrorType.SERVER_RESPONSE_ERROR,
                    responseFail?.message,
                    responseFail?.code
                )
            )
        } catch (e: Exception) {
            return@withContext Either.failure(
                Failure(
                    ErrorType.SERVER_ERROR,
                    e.message
                )
            )
        }
    }

    /** Xu ly nghiep vu cua ham trackingHistory. */
    override suspend fun trackingHistory(
        beginTime: Long,
        endTime: Long,
    ): Either<Failure, List<TrackingHistoryInformation>?> = withContext(Dispatchers.IO) {
        HandleApiResponse.whenInternetError(networkService)?.let {
            return@withContext it
        }

        try {
            val response = remoteDataSource.trackingHistory(beginTime, endTime).execute()

            if (response.isSuccessful) {
                return@withContext Either.success(response.body()?.data)
            }

            val responseFail = response.toGofaApiResponseFail()
            return@withContext Either.failure(
                Failure(
                    ErrorType.SERVER_RESPONSE_ERROR,
                    responseFail?.message,
                    responseFail?.code
                )
            )
        } catch (e: Exception) {
            return@withContext Either.failure(
                Failure(
                    ErrorType.SERVER_ERROR,
                    e.message
                )
            )
        }
    }

    /** Xu ly nghiep vu cua ham trackingReverseMultipleLocation. */
    override suspend fun trackingReverseMultipleLocation(points: List<Map<String, Double>>): Either<Failure, List<TrackingHistoryLocationName>> = withContext(
        Dispatchers.IO) {
        HandleApiResponse.whenInternetError(networkService)?.let {
            return@withContext it
        }
        
        if (BuildConfig.GOONG_API_KEY.isBlank()) {
            return@withContext Either.failure(
                Failure(ErrorType.SERVER_RESPONSE_ERROR, "Missing GOONG_API_KEY")
            )
        }

        try {
            val results = points.map { point ->
                async {
                    val lat = point["lat"] ?: 0.0
                    val lon = point["lon"] ?: 0.0
                    val latlng = "$lat,$lon"
                    
                    val response = goongApiService.getGeocodeStreet(
                        apiKey = BuildConfig.GOONG_API_KEY,
                        latlng = latlng
                    )
                    
                    if (response.isSuccessful) {
                        val firstResult = response.body()?.results?.firstOrNull()
                        val name = firstResult?.name ?: firstResult?.formattedAddress ?: "Không xác định"
                        TrackingHistoryLocationName(lat, lon, name)
                    } else {
                        TrackingHistoryLocationName(lat, lon, "Không xác định")
                    }
                }
            }.awaitAll()
            
            return@withContext Either.success(results)
        } catch (e: Exception) {
            return@withContext Either.failure(
                Failure(
                    ErrorType.SERVER_ERROR,
                    e.message
                )
            )
        }
    }
}
