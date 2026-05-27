package com.n3t.mobile.utils.validation;

/** Mo ta vai tro cua GofaValidation trong module hien tai. */
object GofaValidation {
    /** Xu ly nghiep vu cua ham isEmailValid. */
    fun isEmailValid(email: String): Boolean {
        return email.contains("@")
    }

    /** Xu ly nghiep vu cua ham isValidatePhoneNumber. */
    fun isValidatePhoneNumber(phoneNumber: String): Boolean {
        return phoneNumber.matches(Regex("^(0|84|\\+84)\\d{9,12}\$"))
    }

    /** Xu ly nghiep vu cua ham isValidatePassword. */
    fun isValidatePassword(password: String): Boolean {
        return password.length >= 6
    }

    /** Xu ly nghiep vu cua ham isValidateLoginPassword. */
    fun isValidateLoginPassword(password: String): Boolean {
        return password.length >= 8 && password.matches(Regex("^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d).+\$"))
    }

    /** Xu ly nghiep vu cua ham isValidateOTP. */
    fun isValidateOTP(otp: String): Boolean {
        return otp.length == 6
    }

    /** Xu ly nghiep vu cua ham isValidateLicensePlateFirst. */
    fun isValidateLicensePlateFirst(licensePlate: String): Boolean {
        return licensePlate.length == 3
    }

    /** Xu ly nghiep vu cua ham isValidateLicensePlateSecond. */
    fun isValidateLicensePlateSecond(licensePlate: String): Boolean {
        // is number and length 4-5
        return licensePlate.length in 4..5 && licensePlate.toIntOrNull() != null
    }

    /** Xu ly nghiep vu cua ham isValidateLicensePlate. */
    fun isValidateLicensePlate(licensePlate: String): Boolean {
        return licensePlate.trim().length in 7..9
    }
}

