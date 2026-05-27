package com.traffic.traffic_be.service;

import com.traffic.traffic_be.dto.Request.RequestTrackingMovementModel;
import com.traffic.traffic_be.dto.Response.TrackingHistoryInformation;

import java.util.List;

/** Khai bao nghiep vu ghi nhan va truy van lich su di chuyen cua user. */
public interface TrackingService {
    /** Luu mot ban ghi toa do di chuyen duoc gui tu client. */
    void saveMovement(RequestTrackingMovementModel request);

    /** Lay cac diem di chuyen trong khoang thoi gian yeu cau. */
    List<TrackingHistoryInformation> getHistory(Long beginTime, Long endTime);
}
