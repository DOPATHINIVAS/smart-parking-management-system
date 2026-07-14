package com.spms.controller;

import com.spms.dto.ApiResponse;
import com.spms.dto.ParkingRecordDTO;
import com.spms.service.ReportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/reports")
@CrossOrigin(origins = "*")
public class ReportController {

    @Autowired
    private ReportService reportService;

    // GET /api/reports/occupancy?date=2025-06-01 — Daily occupancy report
    @GetMapping("/occupancy")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getDailyOccupancyReport(
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {

        if (date == null) date = LocalDate.now();
        Map<String, Object> report = reportService.getDailyOccupancyReport(date);
        return ResponseEntity.ok(ApiResponse.success("Daily occupancy report generated", report));
    }

    // GET /api/reports/revenue?startDate=2025-01-01&endDate=2025-12-31 — Revenue report
    @GetMapping("/revenue")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getRevenueReport(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {

        Map<String, Object> report = reportService.getRevenueReport(startDate, endDate);
        return ResponseEntity.ok(ApiResponse.success("Revenue report generated", report));
    }

    // GET /api/reports/vehicle/{vehicleId} — Parking history per vehicle
    @GetMapping("/vehicle/{vehicleId}")
    public ResponseEntity<ApiResponse<List<ParkingRecordDTO>>> getVehicleHistory(
            @PathVariable Long vehicleId) {
        List<ParkingRecordDTO> history = reportService.getParkingHistoryByVehicle(vehicleId);
        return ResponseEntity.ok(ApiResponse.success("Vehicle parking history retrieved", history));
    }
}
