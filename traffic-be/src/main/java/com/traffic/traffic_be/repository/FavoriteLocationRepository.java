package com.traffic.traffic_be.repository;

import com.traffic.traffic_be.entity.FavoriteLocation;
import com.traffic.traffic_be.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/** Repository truy van va ghi du lieu dia diem yeu thich cua user. */
public interface FavoriteLocationRepository extends JpaRepository<FavoriteLocation, Long> {
    /** Lay tat ca dia diem yeu thich thuoc ve mot user. */
    List<FavoriteLocation> findByUser(User user);

    /** Kiem tra trung toa do trong danh sach yeu thich cua mot user. */
    boolean existsByLatitudeAndLongitudeAndUser(Double latitude, Double longitude, User user);
}
