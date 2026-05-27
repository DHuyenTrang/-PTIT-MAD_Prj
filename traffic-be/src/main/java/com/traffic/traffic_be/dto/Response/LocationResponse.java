package com.traffic.traffic_be.dto.Response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
/** Response tra ve thong tin dia diem yeu thich hoac lich su tim kiem. */
public class LocationResponse {
    /** Id ban ghi trong database. */
    private Long id;

    /** Ten dia diem hoac tu khoa tim kiem. */
    private String name;

    /** Dia chi day du cua dia diem. */
    private String address;

    /** Vi do cua dia diem. */
    private Double latitude;

    /** Kinh do cua dia diem. */
    private Double longitude;
}
