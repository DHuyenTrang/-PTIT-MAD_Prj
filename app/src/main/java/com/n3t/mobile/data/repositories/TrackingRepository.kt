package com.n3t.mobile.data.repositories

import com.n3t.mobile.data.model.api_util.Either
import com.n3t.mobile.data.model.api_util.Failure
import com.n3t.mobile.data.model.tracking.RequestTrackingMovementModel
import com.n3t.mobile.data.model.tracking.RequestTrackingMovementModelV2
import com.n3t.mobile.data.model.tracking.TrackingHistoryInformation
import com.n3t.mobile.data.model.tracking.TrackingHistoryLocationName
import com.google.gson.JsonElement

interface TrackingRepository {
    suspend fun trackingMovement(body: RequestTrackingMovementModel): Either<Failure, JsonElement?>

    suspend fun trackingMovementV2(body: RequestTrackingMovementModelV2): Either<Failure, JsonElement?>

    suspend fun trackingHistory(
        beginTime: Long,
        endTime: Long,
    ): Either<Failure, List<TrackingHistoryInformation>?>

    suspend fun trackingReverseMultipleLocation(points: List<Map<String, Double>>): Either<Failure, List<TrackingHistoryLocationName>?>
}
