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
/** Mo ta vai tro cua MovingHistory trong module hien tai. */
public class MovingHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    private Double lat;
    private Double lon;
    
    private Integer speedMax;
    private Integer speedCurrent;
    private Double bearing;
    
    private Long timestamp;
    private String name;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;
}
