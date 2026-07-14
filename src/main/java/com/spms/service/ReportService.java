package com.spms.service;

import com.spms.dto.ParkingRecordDTO;
import com.spms.dto.PaymentDTO;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface ReportService {

    Map<String, Object> getDailyOccupancyReport(LocalDate date);

    Map<String, Object> getRevenueReport(LocalDate startDate, LocalDate endDate);

    List<ParkingRecordDTO> getParkingHistoryByVehicle(Long vehicleId);
}
