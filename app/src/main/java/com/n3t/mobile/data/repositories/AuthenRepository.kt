package com.n3t.mobile.data.repositories

import com.n3t.mobile.core.services.NetworkService
import com.n3t.mobile.data.api.HandleApiResponse
import com.n3t.mobile.data.datasources.remote.N3TApiService
import com.n3t.mobile.data.model.api_util.Either
import com.n3t.mobile.data.model.api_util.ErrorType
import com.n3t.mobile.data.model.api_util.Failure
import com.n3t.mobile.data.model.api_util.toApiResponseFail
import com.n3t.mobile.data.model.authen.LogoutResponse
import com.google.gson.JsonElement
import com.n3t.mobile.data.model.authen.login.*
import com.n3t.mobile.data.model.authen.refresh_token.RefreshTokenRequest
import com.n3t.mobile.data.model.authen.refresh_token.RefreshTokenResponse
import com.n3t.mobile.data.model.authen.verify_otp.VerifyOTPData
import com.n3t.mobile.data.model.authen.verify_otp.VerifyOTPRequest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Repository khai bao cac nghiep vu xac thuc tai khoan dung o tang ViewModel. */
interface AuthenRepository {
    /** Kiem tra email da co tai khoan hay chua de quyet dinh luong dang ky/dang nhap. */
    suspend fun checkEmailExist(email: String): Either<Failure, GetAccountStatusResponse>
    /** Dang nhap bang email va mat khau, tra ve token neu thong tin hop le. */
    suspend fun loginWithPassword(data: LoginWithPasswordRequest): Either<Failure, LoginWithPasswordResponse?>
    /** Gui lai ma OTP cho email trong cac luong dang ky, dang nhap OTP hoac quen mat khau. */
    suspend fun resendOtp(data: ReSendOtpRequest): Either<Failure, ReSendOtpResponse?>
    /** Xac thuc ma OTP cho tai khoan da ton tai va tra ve thong tin phien dang nhap. */
    suspend fun verifyOTP(data: VerifyOTPRequest): Either<Failure, VerifyOTPData?>
    /** Dang ky tai khoan moi sau khi nguoi dung nhap dung OTP. */
    suspend fun register(data: VerifyOTPRequest): Either<Failure, VerifyOTPData?>
    /** Lam moi access token bang refresh token khi phien dang nhap sap het han/da het han. */
    suspend fun refreshToken(data: RefreshTokenRequest): Either<Failure, RefreshTokenResponse?>
    /** Khoi tao luong quen mat khau cho email cua nguoi dung. */
    suspend fun forgotPassword(data: PasswordForgotRequest): Either<Failure, PasswordForgotResponse?>
    /** Cap nhat mat khau bang mat khau cu hoac OTP tuy theo luong nghiep vu. */
    suspend fun updatePassword(data: PasswordUpdateRequest): Either<Failure, PasswordUpdateResponse?>
    /** Dang xuat tai khoan hien tai tren backend. */
    suspend fun logout(): Either<Failure, LogoutResponse?>
    /** Lay thong tin ho so nguoi dung dang dang nhap. */
    suspend fun getUserProfile(): Either<Failure, JsonElement>
}

/** Cai dat AuthenRepository, goi API tren Dispatchers.IO va chuan hoa loi thanh Either. */
class AuthenRepositoryImpl(
    private val remoteDataSource: N3TApiService,
    private val networkService: NetworkService,
) : AuthenRepository {

    /** Goi API kiem tra trang thai tai khoan sau khi da kiem tra ket noi mang. */
    override suspend fun checkEmailExist(email: String): Either<Failure, GetAccountStatusResponse> =
        withContext(Dispatchers.IO) {
            HandleApiResponse.whenInternetError(networkService)?.let {
                return@withContext it
            }
            try {
                val data = GetAccountStatus(email)
                val response = remoteDataSource.checkEmailExist(data).execute()
                if (response.isSuccessful) {
                    val body = response.body()
                    if (body != null) {
                        return@withContext Either.success(body)
                    }
                }
                val responseFail = response.toApiResponseFail()?.message
                return@withContext Either.failure(
                    Failure(ErrorType.SERVER_RESPONSE_ERROR)
                )
            } catch (e: Exception) {
                return@withContext Either.failure(Failure(ErrorType.SERVER_ERROR))
            }
        }



    /** Goi API dang nhap bang mat khau va tra ve response dang nhap neu backend thanh cong. */
    override suspend fun loginWithPassword(data: LoginWithPasswordRequest): Either<Failure, LoginWithPasswordResponse?> =
        withContext(Dispatchers.IO) {
            HandleApiResponse.whenInternetError(networkService)?.let {
                return@withContext it
            }
            try {
                val response = remoteDataSource.loginWithPassword(data).execute()
                if (response.isSuccessful) {
                    val body = response.body()
                    if (body != null) {
                        return@withContext Either.success(body)
                    }
                }
                val responseFail = response.toApiResponseFail()?.message
                return@withContext Either.failure(
                    Failure(ErrorType.SERVER_RESPONSE_ERROR)
                )
            } catch (e: Exception) {
                return@withContext Either.failure(Failure(ErrorType.SERVER_ERROR))
            }
        }

    /** Goi API gui lai OTP, dung chung cho dang ky va dang nhap bang OTP. */
    override suspend fun resendOtp(data: ReSendOtpRequest): Either<Failure, ReSendOtpResponse?> =
        withContext(Dispatchers.IO) {
            HandleApiResponse.whenInternetError(networkService)?.let {
                return@withContext it
            }
            try {
                val response = remoteDataSource.reSendOtp(data).execute()
                if (response.isSuccessful) {
                    response.body()?.let { return@withContext Either.success(it) }
                }
                val responseFail = response.toApiResponseFail()?.message
                return@withContext Either.failure(
                    Failure(ErrorType.SERVER_RESPONSE_ERROR)
                )
            } catch (e: Exception) {
                return@withContext Either.failure(Failure(ErrorType.SERVER_ERROR))
            }
        }

    /** Goi API xac thuc OTP cho tai khoan da dang ky. */
    override suspend fun verifyOTP(data: VerifyOTPRequest): Either<Failure, VerifyOTPData?> =
        withContext(Dispatchers.IO) {
            HandleApiResponse.whenInternetError(networkService)?.let { return@withContext it }
            try {
                val response = remoteDataSource.verifyOTP(data).execute()
                if (response.isSuccessful) {
                    response.body()?.let { return@withContext Either.success(it) }
                }
                val responseFail = response.toApiResponseFail()?.message
                return@withContext Either.failure(
                    Failure(ErrorType.SERVER_RESPONSE_ERROR)
                )
            } catch (e: Exception) {
                return@withContext Either.failure(Failure(ErrorType.SERVER_ERROR))
            }
        }

    /** Goi API dang ky tai khoan va boc tach truong data tu ApiResponse cua backend. */
    override suspend fun register(data: VerifyOTPRequest): Either<Failure, VerifyOTPData?> =
        withContext(Dispatchers.IO) {
            HandleApiResponse.whenInternetError(networkService)?.let { return@withContext it }
            try {
                // Notice that `register` in N3TApiService returns ApiResponse<VerifyOTPData>, we need to map it if needed.
                val response = remoteDataSource.register(data).execute()
                if (response.isSuccessful) {
                    // Extracting the data field from ApiResponse
                    val body = response.body()
                    if (body != null && body.success == true) {
                        return@withContext Either.success(body.data)
                    }
                }
                val responseFail = response.toApiResponseFail()?.message
                return@withContext Either.failure(
                    Failure(ErrorType.SERVER_RESPONSE_ERROR)
                )
            } catch (e: Exception) {
                return@withContext Either.failure(Failure(ErrorType.SERVER_ERROR))
            }
        }

    /** Goi API refresh token de cap nhat access token cho phien dang nhap. */
    override suspend fun refreshToken(data: RefreshTokenRequest): Either<Failure, RefreshTokenResponse?> =
        withContext(Dispatchers.IO) {
            HandleApiResponse.whenInternetError(networkService)?.let { return@withContext it }
            try {
                val response = remoteDataSource.refreshToken(data).execute()
                if (response.isSuccessful) {
                    response.body()?.let { return@withContext Either.success(it) }
                }
                val responseFail = response.toApiResponseFail()?.message
                return@withContext Either.failure(
                    Failure(ErrorType.SERVER_RESPONSE_ERROR)
                )
            } catch (e: Exception) {
                return@withContext Either.failure(Failure(ErrorType.SERVER_ERROR))
            }
        }

    /** Goi API quen mat khau de backend bat dau quy trinh xac thuc qua email/OTP. */
    override suspend fun forgotPassword(data: PasswordForgotRequest): Either<Failure, PasswordForgotResponse?> =
        withContext(Dispatchers.IO) {
            HandleApiResponse.whenInternetError(networkService)?.let { return@withContext it }
            try {
                val response = remoteDataSource.forgotPassword(data).execute()
                if (response.isSuccessful) {
                    response.body()?.let { return@withContext Either.success(it) }
                }
                val responseFail = response.toApiResponseFail()?.message
                return@withContext Either.failure(
                    Failure(ErrorType.SERVER_RESPONSE_ERROR)
                )
            } catch (e: Exception) {
                return@withContext Either.failure(Failure(ErrorType.SERVER_ERROR))
            }
        }

    /** Goi API cap nhat mat khau va tra ve trang thai thanh cong/that bai tu backend. */
    override suspend fun updatePassword(data: PasswordUpdateRequest): Either<Failure, PasswordUpdateResponse?> =
        withContext(Dispatchers.IO) {
            HandleApiResponse.whenInternetError(networkService)?.let { return@withContext it }
            try {
                val response = remoteDataSource.updatePassword(data).execute()
                if (response.isSuccessful) {
                    response.body()?.let { return@withContext Either.success(it) }
                }
                val responseFail = response.toApiResponseFail()?.message
                return@withContext Either.failure(
                    Failure(ErrorType.SERVER_RESPONSE_ERROR)
                )
            } catch (e: Exception) {
                return@withContext Either.failure(Failure(ErrorType.SERVER_ERROR))
            }
        }

    /** Goi API dang xuat va giu loi o dang Failure de ViewModel hien thi thong bao phu hop. */
    override suspend fun logout(): Either<Failure, LogoutResponse?> =
        withContext(Dispatchers.IO) {
            HandleApiResponse.whenInternetError(networkService)?.let { return@withContext it }
            try {
                val response = remoteDataSource.logout().execute()
                if (response.isSuccessful) {
                    response.body()?.let { return@withContext Either.success(it) }
                }
                val responseFail = response.toApiResponseFail()?.message
                return@withContext Either.failure(
                    Failure(ErrorType.SERVER_RESPONSE_ERROR)
                )
            } catch (e: Exception) {
                return@withContext Either.failure(Failure(ErrorType.SERVER_ERROR))
            }
        }

    /** Goi API lay ho so nguoi dung, tra loi neu body rong duoc xem la loi response. */
    override suspend fun getUserProfile(): Either<Failure, JsonElement> =
        withContext(Dispatchers.IO) {
            HandleApiResponse.whenInternetError(networkService)?.let { return@withContext it }
            try {
                val response = remoteDataSource.getUserProfile().execute()
                if (response.isSuccessful) {
                    response.body()?.let { return@withContext Either.success(it) }
                        ?: return@withContext Either.failure(Failure(ErrorType.SERVER_RESPONSE_ERROR))
                }
                return@withContext Either.failure(Failure(ErrorType.SERVER_RESPONSE_ERROR))
            } catch (e: Exception) {
                return@withContext Either.failure(Failure(ErrorType.SERVER_ERROR))
            }
        }
}


