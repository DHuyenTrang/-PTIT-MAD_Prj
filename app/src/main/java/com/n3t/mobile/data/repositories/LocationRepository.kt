package com.n3t.mobile.data.repositories

import com.n3t.mobile.core.services.NetworkService
import com.n3t.mobile.data.api.HandleApiResponse
import com.n3t.mobile.data.datasources.remote.N3TApiService
import com.n3t.mobile.data.model.api_util.Either
import com.n3t.mobile.data.model.api_util.ErrorType
import com.n3t.mobile.data.model.api_util.Failure
import com.n3t.mobile.data.model.location.LocationRequest
import com.n3t.mobile.data.model.location.LocationResponse
import com.google.gson.JsonElement
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

interface LocationRepository {
    suspend fun addFavoriteLocation(request: LocationRequest): Either<Failure, JsonElement?>
    suspend fun getFavoriteLocations(): Either<Failure, List<LocationResponse>>
    suspend fun saveSearchHistory(request: LocationRequest): Either<Failure, JsonElement?>
    suspend fun getRecentLocations(): Either<Failure, List<LocationResponse>>
}

class LocationRepositoryImpl(
    private val remoteDataSource: N3TApiService,
    private val networkService: NetworkService
) : LocationRepository {

    override suspend fun addFavoriteLocation(request: LocationRequest): Either<Failure, JsonElement?> =
        withContext(Dispatchers.IO) {
            HandleApiResponse.whenInternetError(networkService)?.let { return@withContext it }
            try {
                val response = remoteDataSource.addFavoriteLocation(request).execute()
                if (response.isSuccessful) return@withContext Either.success(response.body())
                return@withContext Either.failure(Failure(ErrorType.SERVER_RESPONSE_ERROR))
            } catch (e: Exception) {
                return@withContext Either.failure(Failure(ErrorType.SERVER_ERROR))
            }
        }

    override suspend fun getFavoriteLocations(): Either<Failure, List<LocationResponse>> =
        withContext(Dispatchers.IO) {
            HandleApiResponse.whenInternetError(networkService)?.let { return@withContext it }
            try {
                val response = remoteDataSource.getFavoriteLocations().execute()
                if (response.isSuccessful) {
                    val body = response.body()
                    val data = body?.data ?: emptyList()
                    return@withContext Either.success(data)
                }
                return@withContext Either.failure(Failure(ErrorType.SERVER_RESPONSE_ERROR))
            } catch (e: Exception) {
                return@withContext Either.failure(Failure(ErrorType.SERVER_ERROR))
            }
        }

    override suspend fun saveSearchHistory(request: LocationRequest): Either<Failure, JsonElement?> =
        withContext(Dispatchers.IO) {
            HandleApiResponse.whenInternetError(networkService)?.let { return@withContext it }
            try {
                val response = remoteDataSource.saveSearchHistory(request).execute()
                if (response.isSuccessful) return@withContext Either.success(response.body())
                return@withContext Either.failure(Failure(ErrorType.SERVER_RESPONSE_ERROR))
            } catch (e: Exception) {
                return@withContext Either.failure(Failure(ErrorType.SERVER_ERROR))
            }
        }

    override suspend fun getRecentLocations(): Either<Failure, List<LocationResponse>> =
        withContext(Dispatchers.IO) {
            HandleApiResponse.whenInternetError(networkService)?.let { return@withContext it }
            try {
                val response = remoteDataSource.getRecentLocations().execute()
                if (response.isSuccessful) {
                    val body = response.body()
                    val data = body?.data ?: emptyList()
                    return@withContext Either.success(data)
                }
                return@withContext Either.failure(Failure(ErrorType.SERVER_RESPONSE_ERROR))
            } catch (e: Exception) {
                return@withContext Either.failure(Failure(ErrorType.SERVER_ERROR))
            }
        }
}
