package com.traffic.traffic_be.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "moving_history")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
/** Entity anh xa bang moving_history, luu tung diem toa do trong qua trinh di chuyen. */
public class MovingHistory {

    /** Khoa chinh cua ban ghi diem di chuyen. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** User so huu ban ghi di chuyen nay. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    /** Vi do tai thoi diem client gui tracking. */
    private Double lat;

    /** Kinh do tai thoi diem client gui tracking. */
    private Double lon;
    
    /** Toc do toi da ghi nhan tren doan duong/hanh trinh. */
    private Integer speedMax;

    /** Toc do hien tai cua phuong tien tai diem tracking. */
    private Integer speedCurrent;

    /** Huong di chuyen theo goc bearing. */
    private Double bearing;
    
    /** Timestamp cua diem di chuyen, co the duoc client gui len hoac server tu gan. */
    private Long timestamp;

    /** Ten mo ta diem tracking, mac dinh la Location update. */
    private String name;

    /** Thoi diem tao ban ghi trong database, duoc Hibernate tu dong gan khi insert. */
    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;
}
