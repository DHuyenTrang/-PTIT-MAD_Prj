package com.traffic.traffic_be.repository;

import com.traffic.traffic_be.entity.MovingHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
/** Repository truy van va ghi du lieu cac diem di chuyen cua user. */
public interface MovingHistoryRepository extends JpaRepository<MovingHistory, Long> {

    /** Lay lich su di chuyen theo user va khoang timestamp, sap xep moi nhat truoc. */
    List<MovingHistory> findByUserIdAndTimestampBetweenOrderByTimestampDesc(Long userId, Long beginTime, Long endTime);
    
}
