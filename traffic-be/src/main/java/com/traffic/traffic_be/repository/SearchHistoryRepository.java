package com.traffic.traffic_be.repository;

import com.traffic.traffic_be.entity.SearchHistory;
import com.traffic.traffic_be.entity.User;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/** Repository truy van va ghi du lieu lich su tim kiem dia diem. */
public interface SearchHistoryRepository extends JpaRepository<SearchHistory, Long> {
    /** Lay lich su tim kiem cua user, sap xep moi nhat truoc va co phan trang/gioi han so luong. */
    List<SearchHistory> findByUserOrderByCreatedAtDesc(User user, Pageable pageable);

    /** Xoa lich su tim kiem theo user, dung khi can don dep du lieu tai khoan. */
    void deleteByUser(User user);
}
