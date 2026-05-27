package com.traffic.traffic_be.dto.Response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
/** Response tra ve mot diem trong lich su di chuyen cua user. */
public class TrackingHistoryInformation {
    /** Vi do cua diem di chuyen. */
    private Double lat;

    /** Kinh do cua diem di chuyen. */
    private Double lon;

    /** Toc do toi da ghi nhan tai hanh trinh/duong di. */
    private Integer speed_max;

    /** Toc do hien tai tai diem di chuyen. */
    private Integer speed_current;

    /** Huong di chuyen theo goc bearing. */
    private Double bearing;

    /** Thoi diem cua diem di chuyen, tra ve theo millisecond cho client. */
    private Long timestamp;

    /** Ten mo ta diem di chuyen. */
    private String name;
}
