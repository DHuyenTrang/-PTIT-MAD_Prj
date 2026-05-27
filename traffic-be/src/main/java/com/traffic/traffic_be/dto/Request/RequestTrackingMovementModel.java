package com.traffic.traffic_be.dto.Request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
/** Request body ghi nhan mot diem di chuyen duoc mobile app gui len backend. */
public class RequestTrackingMovementModel {
    /** Vi do hien tai cua thiet bi. */
    private Double lat;

    /** Kinh do hien tai cua thiet bi. */
    private Double lon;

    /** Toc do toi da ghi nhan duoc tu client. */
    private Integer speedMax;

    /** Toc do hien tai cua phuong tien/thiet bi. */
    private Integer speedCurrent;

    /** Huong di chuyen theo goc bearing. */
    private Double bearing;

    /** Thoi diem tracking do client gui len, neu null thi server tu gan. */
    private Long timestamp;

    /** Trang thai quyen tracking/location phia client, phuc vu tuong thich payload V2. */
    private Boolean trackingPermission;
    
    // Cac truong mo rong V2 co the duoc client gui len, hien tai chua dung trong logic luu lich su.
    private Long osm_id;
    private String model_id;
    private String model_name;
    private Float altitude;
    private String os;
    private String os_version;
    private String app_version;
    private Integer protocol;
}
