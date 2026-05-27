package com.traffic.traffic_be.service;

import com.traffic.traffic_be.dto.Request.RequestTrackingMovementModel;
import com.traffic.traffic_be.dto.Response.TrackingHistoryInformation;

import java.util.List;

/** Mo ta vai tro cua TrackingService trong module hien tai. */
public interface TrackingService {
    void saveMovement(RequestTrackingMovementModel request);
    List<TrackingHistoryInformation> getHistory(Long beginTime, Long endTime);
}
