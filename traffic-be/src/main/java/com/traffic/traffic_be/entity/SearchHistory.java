package com.traffic.traffic_be.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.*;
import jakarta.persistence.Table;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "search_history")
@Getter@Setter
@NoArgsConstructor@AllArgsConstructor
@Builder
/** Entity anh xa bang search_history, luu cac dia diem/tu khoa user da tim kiem. */
public class SearchHistory {
    /** Khoa chinh cua ban ghi lich su tim kiem. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Tu khoa hoac ten dia diem user da tim kiem. */
    private String keyword;      // Tu khoa hoac ten dia diem user da tim kiem.

    /** Dia chi day du cua ket qua tim kiem. */
    private String address;    // Dia chi day du cua ket qua tim kiem.

    /** Vi do cua ket qua tim kiem. */
    private Double latitude;

    /** Kinh do cua ket qua tim kiem. */
    private Double longitude;

    /** Thoi diem tao ban ghi, duoc Hibernate tu dong gan khi insert. */
    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;

    /** User so huu lich su tim kiem nay. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id",nullable = false)
    private User user;

}
