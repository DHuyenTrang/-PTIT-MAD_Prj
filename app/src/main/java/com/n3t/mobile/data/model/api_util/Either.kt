package com.n3t.mobile.data.model.api_util

import android.content.Context
import com.n3t.mobile.R

/** Mo ta vai tro cua Either trong module hien tai. */
sealed class Either<out F, out S> {
    /** Mo ta vai tro cua Failure trong module hien tai. */
    data class Failure<out F> internal constructor(val value: F) : Either<F, Nothing>() {
        companion object {
            /** Xu ly nghiep vu cua ham invoke. */
            operator fun <F> invoke(f: F): Either<F, Nothing> = Failure(f)
        }
    }

    /** Mo ta vai tro cua Success trong module hien tai. */
    data class Success<out S> internal constructor(val value: S) : Either<Nothing, S>() {
        companion object {
            /** Xu ly nghiep vu cua ham invoke. */
            operator fun <S> invoke(s: S): Either<Nothing, S> = Success(s)
        }
    }

    companion object {
        /** Xu ly nghiep vu cua ham success. */
        fun <S> success(value: S): Either<Nothing, S> = Success(value)
        /** Xu ly nghiep vu cua ham failure. */
        fun <F> failure(value: F): Either<F, Nothing> = Failure(value)
    }
}


/** Xu ly nghiep vu cua ham Either. */
fun <F, S> Either<F, S>.isLeft() = this is Either.Failure
/** Xu ly nghiep vu cua ham Either. */
fun <F, S> Either<F, S>.isRight() = this is Either.Success

val <F, S> Either<F, S>.right: S?
    get() = (this as? Either.Success)?.value

val <F, S> Either<F, S>.left: F?
    get() = (this as? Either.Failure)?.value

/** Xu ly nghiep vu cua ham Either. */
fun <F, S> Either<F, S>.whenLeftRight(
    left: (F) -> Unit,
    right: (S) -> Unit
) {
    when (this) {
        is Either.Failure -> left(value)
        is Either.Success -> right(value)
    }
}

/** Xu ly nghiep vu cua ham Either. */
fun <F, S> Either<F, S>.whenLeft(
    left: (F) -> Unit
) {
    if(isLeft()) {
        left((this as Either.Failure).value)
    }
}

/** Xu ly nghiep vu cua ham Either. */
fun <F, S> Either<F, S>.whenRight(
    right: (S) -> Unit
) {
    if(isRight()) {
        right((this as Either.Success).value)
    }
}

/** Xu ly nghiep vu cua ham Failure. */
fun Failure.getErrorMessage(context: Context): String? {
    return when (this.errorType) {
        ErrorType.LOST_INTERNET -> context.getString(R.string.error_lost_internet)
        ErrorType.SERVER_RESPONSE_ERROR -> null
        ErrorType.SERVER_ERROR -> context.getString(R.string.error_server_message)
        ErrorType.REQUEST_TIMEOUT -> context.getString(R.string.error_request_timeout)
        else -> context.getString(R.string.error_some_thing_wrong)
    }
}

