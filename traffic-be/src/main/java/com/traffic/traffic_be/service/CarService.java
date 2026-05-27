package com.traffic.traffic_be.service;

import java.util.List;

/** Mo ta vai tro cua CarService trong module hien tai. */
public interface CarService {
    void addLicensePlate(String licensePlate);
    List<String> getLicensePlates();
    void deleteLicensePlates(List<String> licensePlates);
}
