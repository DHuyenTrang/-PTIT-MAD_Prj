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
/** Mo ta vai tro cua TrackingServiceImpl trong module hien tai. */
public class TrackingServiceImpl implements TrackingService {

    private final MovingHistoryRepository movingHistoryRepository;
    private final UserRepository userRepository;

    @Override
    /** Xu ly nghiep vu cua ham saveMovement. */
    public void saveMovement(RequestTrackingMovementModel request) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User không tồn tại"));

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

        movingHistoryRepository.save(history);
    }

    @Override
    /** Xu ly nghiep vu cua ham getHistory. */
    public List<TrackingHistoryInformation> getHistory(Long beginTime, Long endTime) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User không tồn tại"));

        // Client queries in ms but tracking events are logged in seconds.
        long bTime = beginTime;
        long eTime = endTime;
        if (bTime > 100000000000L) {
            bTime = bTime / 1000;
        }
        if (eTime > 100000000000L) {
            eTime = eTime / 1000;
        }

        List<MovingHistory> histories = movingHistoryRepository.findByUserIdAndTimestampBetweenOrderByTimestampDesc(
                user.getId(), bTime, eTime
        );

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
