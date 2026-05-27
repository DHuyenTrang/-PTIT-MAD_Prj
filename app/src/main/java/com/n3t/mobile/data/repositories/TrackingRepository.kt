package com.n3t.mobile.data.repositories

import com.n3t.mobile.data.model.api_util.Either
import com.n3t.mobile.data.model.api_util.Failure
import com.n3t.mobile.data.model.tracking.RequestTrackingMovementModel
import com.n3t.mobile.data.model.tracking.RequestTrackingMovementModelV2
import com.n3t.mobile.data.model.tracking.TrackingHistoryInformation
import com.n3t.mobile.data.model.tracking.TrackingHistoryLocationName
import com.google.gson.JsonElement

/** Mo ta vai tro cua TrackingRepository trong module hien tai. */
interface TrackingRepository {
    /** Xu ly nghiep vu cua ham trackingMovement. */
    suspend fun trackingMovement(body: RequestTrackingMovementModel): Either<Failure, JsonElement?>

    /** Xu ly nghiep vu cua ham trackingMovementV2. */
    suspend fun trackingMovementV2(body: RequestTrackingMovementModelV2): Either<Failure, JsonElement?>

    /** Xu ly nghiep vu cua ham trackingHistory. */
    suspend fun trackingHistory(
        beginTime: Long,
        endTime: Long,
    ): Either<Failure, List<TrackingHistoryInformation>?>

    /** Xu ly nghiep vu cua ham trackingReverseMultipleLocation. */
    suspend fun trackingReverseMultipleLocation(points: List<Map<String, Double>>): Either<Failure, List<TrackingHistoryLocationName>?>
}
