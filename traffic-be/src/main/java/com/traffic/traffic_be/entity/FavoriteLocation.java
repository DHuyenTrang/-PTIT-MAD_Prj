package com.traffic.traffic_be.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.*;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "favorite_locations")
@Data
@NoArgsConstructor @AllArgsConstructor
@Builder
/** Entity anh xa bang favorite_locations, luu dia diem ma user da danh dau yeu thich. */
public class FavoriteLocation {
    /** Khoa chinh cua ban ghi dia diem yeu thich. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Ten dia diem hien thi tren ung dung. */
    @Column(nullable = false)
    private String name;

    /** Dia chi day du cua dia diem, neu client/API ban do tra ve. */
    private String address;

    /** Vi do cua dia diem. */
    @Column(nullable = false)
    private Double latitude;

    /** Kinh do cua dia diem. */
    @Column(nullable = false)
    private Double longitude;

    /** User so huu dia diem yeu thich nay. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
}
