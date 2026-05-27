package com.traffic.traffic_be.service.Impl;

import com.traffic.traffic_be.dto.Request.LocationRequest;
import com.traffic.traffic_be.dto.Response.LocationResponse;
import com.traffic.traffic_be.entity.FavoriteLocation;
import com.traffic.traffic_be.entity.SearchHistory;
import com.traffic.traffic_be.entity.User;
import com.traffic.traffic_be.repository.FavoriteLocationRepository;
import com.traffic.traffic_be.repository.SearchHistoryRepository;
import com.traffic.traffic_be.repository.UserRepository;
import com.traffic.traffic_be.service.LocationService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
/** Cai dat nghiep vu luu dia diem yeu thich va lich su tim kiem theo user dang dang nhap. */
public class LocationServiceImpl implements LocationService {
    /** Repository doc thong tin user tu database theo email trong JWT. */
    private final UserRepository userRepository;

    /** Repository thao tac bang favorite_locations. */
    private final FavoriteLocationRepository locationRepository;

    /** Repository thao tac bang search_history. */
    private final SearchHistoryRepository searchHistoryRepository;

    @Override
    /** Kiem tra user, tranh trung toa do, sau do luu dia diem yeu thich vao database. */
    public void addFavoriteLocation(LocationRequest request) {
        // Lay email cua user tu SecurityContext sau khi JWT da duoc filter xac thuc.
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User không tồn tại"));

        // Goi database de kiem tra user da luu cung cap toa do nay trong danh sach yeu thich chua.
        if (locationRepository.existsByLatitudeAndLongitudeAndUser(request.getLatitude(), request.getLongitude(), user)) {
            throw new RuntimeException("Địa điểm này đã có trong danh sách yêu thích!");
        }

        // 3. Lưu vào DB
        // Tao entity tu request truoc khi ghi vao bang favorite_locations.
        FavoriteLocation location = FavoriteLocation.builder()
                .name(request.getName())
                .address(request.getAddress())
                .latitude(request.getLatitude())
                .longitude(request.getLongitude())
                .user(user)
                .build();

        // Goi JPA repository de insert dia diem yeu thich vao database.
        locationRepository.save(location);
    }

    @Override
    /** Lay cac dia diem yeu thich cua user hien tai va map sang DTO tra ve cho client. */
    public List<LocationResponse> getMyFavoriteLocations() {
        // Lay user hien tai de chi tra ve du lieu thuoc tai khoan dang dang nhap.
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User không tồn tại"));

        // Goi database lay danh sach favorite_locations va chuyen entity thanh response an toan cho API.
        return locationRepository.findByUser(user).stream()
                .map(loc -> LocationResponse.builder()
                        .id(loc.getId())
                        .name(loc.getName())
                        .address(loc.getAddress())
                        .latitude(loc.getLatitude())
                        .longitude(loc.getLongitude())
                        .build())
                .collect(Collectors.toList());
    }

    @Override
    /** Luu dia diem hoac tu khoa ma user vua tim kiem vao bang lich su. */
    public void saveSearchHistory(LocationRequest request) {
        // Lay user hien tai de gan ban ghi lich su tim kiem dung tai khoan.
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User không tồn tại"));

        // Map request tu client sang entity search_history.
        SearchHistory history = SearchHistory.builder()
                .keyword(request.getName())
                .address(request.getAddress())
                .latitude(request.getLatitude())
                .longitude(request.getLongitude())
                .user(user)
                .build();

        // Goi JPA repository de insert ban ghi lich su tim kiem vao database.
        searchHistoryRepository.save(history);
    }

    @Override
    /** Lay toi da 10 ket qua tim kiem gan day cua user hien tai. */
    public List<LocationResponse> getRecentSearches() {
        // Lay user hien tai de loc lich su tim kiem theo tai khoan.
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User không tồn tại"));


        // Gioi han 10 ban ghi moi nhat de response nhe hon va phu hop man hinh mobile.
        Pageable topTen = PageRequest.of(0, 10);
        // Goi database lay search_history theo thoi gian giam dan va map sang DTO dung chung voi dia diem.
        return searchHistoryRepository.findByUserOrderByCreatedAtDesc(user, topTen).stream()
                .map(h -> LocationResponse.builder()
                        .id(h.getId())
                        .name(h.getKeyword())
                        .address(h.getAddress())
                        .latitude(h.getLatitude())
                        .longitude(h.getLongitude())
                        .build())
                .collect(Collectors.toList());
    }
}
