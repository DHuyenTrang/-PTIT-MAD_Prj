package com.traffic.traffic_be.dto.Response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
/** Mo ta vai tro cua LocationResponse trong module hien tai. */
public class LocationResponse {
    private Long id;
    private String name;
    private String address;
    private Double latitude;
    private Double longitude;
}
