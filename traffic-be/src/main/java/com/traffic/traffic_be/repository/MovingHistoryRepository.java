package com.traffic.traffic_be.repository;

import com.traffic.traffic_be.entity.MovingHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
/** Mo ta vai tro cua MovingHistoryRepository trong module hien tai. */
public interface MovingHistoryRepository extends JpaRepository<MovingHistory, Long> {
    
    List<MovingHistory> findByUserIdAndTimestampBetweenOrderByTimestampDesc(Long userId, Long beginTime, Long endTime);
    
}
