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
public class TrackingServiceImpl implements TrackingService {

    private final MovingHistoryRepository movingHistoryRepository;
    private final UserRepository userRepository;

    @Override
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
    public List<TrackingHistoryInformation> getHistory(Long beginTime, Long endTime) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User không tồn tại"));

        List<MovingHistory> histories = movingHistoryRepository.findByUserIdAndTimestampBetweenOrderByTimestampDesc(
                user.getId(), beginTime, endTime
        );

        return histories.stream().map(h -> TrackingHistoryInformation.builder()
                .lat(h.getLat())
                .lon(h.getLon())
                .speed_max(h.getSpeedMax())
                .speed_current(h.getSpeedCurrent())
                .bearing(h.getBearing())
                .timestamp(h.getTimestamp())
                .name(h.getName())
                .build()
        ).collect(Collectors.toList());
    }
}
