package com.traffic.traffic_be.dto.Request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
/** Mo ta vai tro cua RequestTrackingMovementModel trong module hien tai. */
public class RequestTrackingMovementModel {
    private Double lat;
    private Double lon;
    private Integer speedMax;
    private Integer speedCurrent;
    private Double bearing;
    private Long timestamp;
    private Boolean trackingPermission;
    
    // Optional V2 fields that might be passed from the client
    private Long osm_id;
    private String model_id;
    private String model_name;
    private Float altitude;
    private String os;
    private String os_version;
    private String app_version;
    private Integer protocol;
}
