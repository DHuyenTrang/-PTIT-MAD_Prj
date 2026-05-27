package com.n3t.mobile.data.api

/** Mo ta vai tro cua ApiEndPoint trong module hien tai. */
object ApiEndPoint {
    // ====== AUTH ======
    const val LOGIN = "/v5/auth/login"
    const val VERIFY_OTP = "/v5/auth/verify-otp-code"
    const val RESEND_OTP = "/v5/auth/resend-otp-code"
    const val INFORMATION = "/v5/auth/information"
    const val REFRESH_TOKEN = "/v5/auth/refresh-token-new"
    const val REGISTER = "/v5/auth/register"
    const val PASSWORD_FORGOT = "/v5/auth/forgot-password"
    const val PASSWORD_UPDATE = "/v5/auth/update-password"
    const val CHECK_EMAIL_EXIST = "/v5/auth/get-account-status"
    const val LOGIN_WITH_PASSWORD = "/v5/auth/login-with-password"
    const val LOGOUT = "/v5/auth/logout"

    // ====== PROFILE ======
    const val USER_PROFILE_APP = "/v5/api/user/profile-app"
    const val CHANGE_PASSWORD = "/v5/api/user/change-password"
    const val DELETE_ACCOUNT = "/v5/api/user/account"

    // ====== LICENSE PLATE (Phạt nguội) ======
    const val LICENSE_PLATE_QUERY = "/api/license-plate/query"
    const val GET_LICENSE_PLATES = "/v5/api/car/listLicensePlate"
    const val DELETE_LICENSE_PLATE = "/v5/api/car/deleteLicensePlate"
    const val CAR_ADD = "/v5/api/car/add"

    // ====== LOCATION ======
    const val LOCATION_FAVORITE = "/v5/api/location/favorite"
    const val LOCATION_HISTORY = "/v5/api/location/history"
    const val LOCATION_RECENT = "/v5/api/location/recent"

    // ====== TRACKING / HISTORY ======
    const val TRACKING_MOVEMENT = "/v5/api/tracking/movement"
    const val TRACKING_HISTORY = "/v5/api/tracking/history"

    // ====== REVERSE GEOCODING ======
    const val REVERSE_LOCATION = "/gateway/nominatim-v3/reverse"

    // ====== AI (ChatGPT / LLM) ======
    const val GPT_PATH = "/v1/chat/completions"
    const val STT_PATH = "/ws/stt"
    const val TTS_PATH = "/ws/tts"
    const val LLM_PATH = "/ws/llm"

    // ====== MEDIA ======
    const val SEARCH_MEDIA = "/search"

    // ====== STATION ======
    const val GET_POIS_STATION = "api/stations"

    // ====== GOONG ======
    const val GOONG_AUTOCOMPLETE = "v2/place/autocomplete"
    const val GOONG_DETAIL = "v2/place/detail"
    const val GOONG_DIRECTION = "v2/direction"
    const val GOONG_GEOCODE_STREET = "v2/geocode/street"
}
