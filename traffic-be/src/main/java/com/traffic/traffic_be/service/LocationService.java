package com.traffic.traffic_be.service;

import com.traffic.traffic_be.dto.Request.LocationRequest;
import com.traffic.traffic_be.dto.Response.LocationResponse;

import java.util.List;

/** Khai bao nghiep vu quan ly dia diem yeu thich va lich su tim kiem. */
public interface LocationService {
    /** Luu mot dia diem vao danh sach yeu thich cua user hien tai. */
    void addFavoriteLocation(LocationRequest request);

    /** Lay danh sach dia diem yeu thich cua user hien tai. */
    List<LocationResponse> getMyFavoriteLocations();

    /** Luu dia diem/tu khoa ma user vua tim kiem. */
    void saveSearchHistory(LocationRequest request);

    /** Lay danh sach tim kiem gan day, sap xep moi nhat truoc. */
    List<LocationResponse> getRecentSearches();
}
