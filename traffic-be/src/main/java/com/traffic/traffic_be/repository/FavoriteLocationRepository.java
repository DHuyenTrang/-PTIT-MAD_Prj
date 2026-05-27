package com.traffic.traffic_be.repository;

import com.traffic.traffic_be.entity.FavoriteLocation;
import com.traffic.traffic_be.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/** Mo ta vai tro cua FavoriteLocationRepository trong module hien tai. */
public interface FavoriteLocationRepository extends JpaRepository<FavoriteLocation, Long> {
    List<FavoriteLocation> findByUser(User user);
    boolean existsByLatitudeAndLongitudeAndUser(Double latitude, Double longitude, User user);
}
