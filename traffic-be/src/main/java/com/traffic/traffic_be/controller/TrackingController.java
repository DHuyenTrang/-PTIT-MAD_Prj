package com.traffic.traffic_be.controller;

import com.traffic.traffic_be.dto.Request.RequestTrackingMovementModel;
import com.traffic.traffic_be.dto.Response.ApiResponse;
import com.traffic.traffic_be.dto.Response.TrackingHistoryInformation;
import com.traffic.traffic_be.service.TrackingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@Tag(name = "Tracking", description = "Quản lý vị trí di chuyển và lộ trình")
/** REST API cho chuc nang ghi nhan toa do va truy van lich su di chuyen. */
public class TrackingController {

    private final TrackingService trackingService;

    @PostMapping("/v5/api/tracking/movement")
    @Operation(summary = "Lưu lại toạ độ di chuyển (Cần Token)")
    /** Nhan toa do hien tai tu mobile app va goi service de luu vao lich su di chuyen. */
    public ResponseEntity<ApiResponse<String>> saveMovement(@Valid @RequestBody RequestTrackingMovementModel request) {
        trackingService.saveMovement(request);
        return ResponseEntity.ok(ApiResponse.success("Đã cập nhật vị trí!", null));
    }

    @GetMapping("/v5/api/tracking/history")
    @Operation(summary = "Lấy danh sách điểm di chuyển trong một khoảng thời gian (Cần Token)")
    /** Lay cac diem di chuyen trong khoang thoi gian client truyen len. */
    public ResponseEntity<ApiResponse<List<TrackingHistoryInformation>>> getHistory(
            @RequestParam("beginTime") Long beginTime,
            @RequestParam("endTime") Long endTime) {
        List<TrackingHistoryInformation> history = trackingService.getHistory(beginTime, endTime);
        return ResponseEntity.ok(ApiResponse.success(history));
    }
}
