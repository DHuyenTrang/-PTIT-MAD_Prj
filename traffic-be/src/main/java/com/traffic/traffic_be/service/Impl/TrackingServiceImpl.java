package com.traffic.traffic_be.service.Impl;

import com.traffic.traffic_be.dto.Request.RequestTrackingMovementModel;
import com.traffic.traffic_be.dto.Response.TrackingHistoryInformation;
import com.traffic.traffic_be.entity.MovingHistory;
import com.traffic.traffic_be.entity.User;
import com.traffic.traffic_be.repository.MovingHistoryRepository;
import com.traffic.traffic_be.repository.UserRepository;
import com.traffic.traffic_be.service.TrackingService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
/** Cai dat nghiep vu luu toa do realtime va lay lich su di chuyen theo khoang thoi gian. */
public class TrackingServiceImpl implements TrackingService {

    /** Repository thao tac bang moving_history. */
    private final MovingHistoryRepository movingHistoryRepository;

    /** Repository doc thong tin user tu database theo email trong JWT. */
    private final UserRepository userRepository;

    @Override
    /** Luu mot diem di chuyen cua user hien tai, gom toa do, toc do, huong va thoi diem. */
    public void saveMovement(RequestTrackingMovementModel request) {
        // Lay email cua user tu SecurityContext sau khi JWT da duoc filter xac thuc.
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User không tồn tại"));

        // Map payload tracking tu client sang entity moving_history de ghi database.
        MovingHistory history = MovingHistory.builder()
                .user(user)
                .lat(request.getLat())
                .lon(request.getLon())
                .speedMax(request.getSpeedMax())
                .speedCurrent(request.getSpeedCurrent())
                .bearing(request.getBearing())
                .timestamp(request.getTimestamp() != null ? request.getTimestamp() : System.currentTimeMillis())
                .name("Location update")
                .build();

        // Goi JPA repository de insert diem di chuyen moi vao database.
        movingHistoryRepository.save(history);
    }

    @Override
    /** Truy van lich su di chuyen cua user hien tai trong khoang beginTime - endTime. */
    public List<TrackingHistoryInformation> getHistory(Long beginTime, Long endTime) {
        // Lay user hien tai de dam bao khong doc lich su di chuyen cua tai khoan khac.
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User không tồn tại"));

        // Client co the gui timestamp theo millisecond, trong khi du lieu cu co the luu theo second.
        long bTime = beginTime;
        long eTime = endTime;
        if (bTime > 100000000000L) {
            bTime = bTime / 1000;
        }
        if (eTime > 100000000000L) {
            eTime = eTime / 1000;
        }

        // Goi database lay cac diem di chuyen theo user va khoang thoi gian, moi nhat truoc.
        List<MovingHistory> histories = movingHistoryRepository.findByUserIdAndTimestampBetweenOrderByTimestampDesc(
                user.getId(), bTime, eTime
        );

        // Map entity sang DTO va chuan hoa timestamp tra ve theo millisecond cho mobile app.
        return histories.stream().map(h -> TrackingHistoryInformation.builder()
                .lat(h.getLat())
                .lon(h.getLon())
                .speed_max(h.getSpeedMax())
                .speed_current(h.getSpeedCurrent())
                .bearing(h.getBearing())
                .timestamp(h.getTimestamp() < 100000000000L ? h.getTimestamp() * 1000 : h.getTimestamp()) // Always return MS to client
                .name(h.getName())
                .build()
        ).collect(Collectors.toList());
    }
}
