package com.traffic.traffic_be.dto.Request;

import lombok.Data;

@Data
/** Request body dung khi client gui dia diem yeu thich hoac lich su tim kiem. */
public class LocationRequest {
    /** Ten dia diem hoac tu khoa tim kiem. */
    private String name;

    /** Dia chi day du cua dia diem. */
    private String address;

    /** Vi do cua dia diem. */
    private Double latitude;

    /** Kinh do cua dia diem. */
    private Double longitude;
}
