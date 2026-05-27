package com.n3t.mobile.data.repositories

import com.n3t.mobile.core.services.NetworkService
import com.n3t.mobile.data.api.HandleApiResponse
import com.n3t.mobile.data.datasources.remote.N3TApiService
import com.n3t.mobile.data.model.api_util.Either
import com.n3t.mobile.data.model.api_util.ErrorType
import com.n3t.mobile.data.model.api_util.Failure
import com.n3t.mobile.data.model.user.ChangePasswordRequest
import com.n3t.mobile.data.model.user.UpdateProfileRequest
import com.google.gson.JsonElement
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Mo ta vai tro cua UserRepository trong module hien tai. */
interface UserRepository {
    /** Xu ly nghiep vu cua ham getUserProfile. */
    suspend fun getUserProfile(): Either<Failure, JsonElement?>
    /** Xu ly nghiep vu cua ham updateUserProfile. */
    suspend fun updateUserProfile(request: UpdateProfileRequest): Either<Failure, JsonElement?>
    /** Xu ly nghiep vu cua ham changePassword. */
    suspend fun changePassword(request: ChangePasswordRequest): Either<Failure, JsonElement?>
    /** Xu ly nghiep vu cua ham deleteAccount. */
    suspend fun deleteAccount(): Either<Failure, JsonElement?>
}

/** Mo ta vai tro cua UserRepositoryImpl trong module hien tai. */
class UserRepositoryImpl(
    private val remoteDataSource: N3TApiService,
    private val networkService: NetworkService
) : UserRepository {

    /** Xu ly nghiep vu cua ham getUserProfile. */
    override suspend fun getUserProfile(): Either<Failure, JsonElement?> =
        withContext(Dispatchers.IO) {
            HandleApiResponse.whenInternetError(networkService)?.let { return@withContext it }
            try {
                val response = remoteDataSource.getUserProfile().execute()
                if (response.isSuccessful) return@withContext Either.success(response.body())
                return@withContext Either.failure(Failure(ErrorType.SERVER_RESPONSE_ERROR))
            } catch (e: Exception) {
                return@withContext Either.failure(Failure(ErrorType.SERVER_ERROR))
            }
        }

    /** Xu ly nghiep vu cua ham updateUserProfile. */
    override suspend fun updateUserProfile(request: UpdateProfileRequest): Either<Failure, JsonElement?> =
        withContext(Dispatchers.IO) {
            HandleApiResponse.whenInternetError(networkService)?.let { return@withContext it }
            try {
                val response = remoteDataSource.updateUserProfile(request).execute()
                if (response.isSuccessful) return@withContext Either.success(response.body())
                return@withContext Either.failure(Failure(ErrorType.SERVER_RESPONSE_ERROR))
            } catch (e: Exception) {
                return@withContext Either.failure(Failure(ErrorType.SERVER_ERROR))
            }
        }

    /** Xu ly nghiep vu cua ham changePassword. */
    override suspend fun changePassword(request: ChangePasswordRequest): Either<Failure, JsonElement?> =
        withContext(Dispatchers.IO) {
            HandleApiResponse.whenInternetError(networkService)?.let { return@withContext it }
            try {
                val response = remoteDataSource.changePassword(request).execute()
                if (response.isSuccessful) return@withContext Either.success(response.body())
                return@withContext Either.failure(Failure(ErrorType.SERVER_RESPONSE_ERROR))
            } catch (e: Exception) {
                return@withContext Either.failure(Failure(ErrorType.SERVER_ERROR))
            }
        }

    /** Xu ly nghiep vu cua ham deleteAccount. */
    override suspend fun deleteAccount(): Either<Failure, JsonElement?> =
        withContext(Dispatchers.IO) {
            HandleApiResponse.whenInternetError(networkService)?.let { return@withContext it }
            try {
                val response = remoteDataSource.deleteAccount().execute()
                if (response.isSuccessful) return@withContext Either.success(response.body())
                return@withContext Either.failure(Failure(ErrorType.SERVER_RESPONSE_ERROR))
            } catch (e: Exception) {
                return@withContext Either.failure(Failure(ErrorType.SERVER_ERROR))
            }
        }
}
