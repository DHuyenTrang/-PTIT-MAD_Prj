package com.traffic.traffic_be.service;

import com.traffic.traffic_be.dto.Request.RequestTrackingMovementModel;
import com.traffic.traffic_be.dto.Response.TrackingHistoryInformation;

import java.util.List;

public interface TrackingService {
    void saveMovement(RequestTrackingMovementModel request);
    List<TrackingHistoryInformation> getHistory(Long beginTime, Long endTime);
}
