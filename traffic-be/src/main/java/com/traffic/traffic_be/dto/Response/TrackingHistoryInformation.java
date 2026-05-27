package com.traffic.traffic_be.dto.Response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
/** Mo ta vai tro cua TrackingHistoryInformation trong module hien tai. */
public class TrackingHistoryInformation {
    private Double lat;
    private Double lon;
    private Integer speed_max;
    private Integer speed_current;
    private Double bearing;
    private Long timestamp;
    private String name;
}
