package com.spms.service;

import com.spms.dto.ParkingRateDTO;

import java.util.List;

public interface ParkingRateService {
    ParkingRateDTO createRate(ParkingRateDTO dto);
    ParkingRateDTO updateRate(Long id, ParkingRateDTO dto);
    void deleteRate(Long id);
    List<ParkingRateDTO> getAllRates();
    ParkingRateDTO getRateForCategory(String category);
}
