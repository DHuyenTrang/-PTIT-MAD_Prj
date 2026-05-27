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

/** Repository khai bao cac thao tac quan ly thong tin nguoi dung trong ung dung. */
interface UserRepository {
    /** Lay thong tin ho so cua nguoi dung dang dang nhap. */
    suspend fun getUserProfile(): Either<Failure, JsonElement?>
    /** Cap nhat thong tin ca nhan nhu ho ten, so dien thoai va anh dai dien. */
    suspend fun updateUserProfile(request: UpdateProfileRequest): Either<Failure, JsonElement?>
    /** Doi mat khau cua nguoi dung bang mat khau cu va mat khau moi. */
    suspend fun changePassword(request: ChangePasswordRequest): Either<Failure, JsonElement?>
    /** Xoa tai khoan nguoi dung hien tai tren he thong backend. */
    suspend fun deleteAccount(): Either<Failure, JsonElement?>
}

/** Cai dat UserRepository, gom lop bao loi mang/server cho cac API nguoi dung. */
class UserRepositoryImpl(
    private val remoteDataSource: N3TApiService,
    private val networkService: NetworkService
) : UserRepository {

    /** Goi API lay ho so nguoi dung sau khi xac nhan thiet bi co ket noi mang. */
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

    /** Goi API cap nhat ho so va tra ve body goc de UI xu ly theo response backend. */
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

    /** Goi API doi mat khau va chuyen loi ket noi/server thanh Failure thong nhat. */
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

    /** Goi API xoa tai khoan cua user dang dang nhap. */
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
