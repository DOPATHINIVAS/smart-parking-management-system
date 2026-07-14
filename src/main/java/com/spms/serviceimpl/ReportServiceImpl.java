package com.spms.serviceimpl;

import com.spms.dto.ParkingRecordDTO;
import com.spms.entity.ParkingRecord;
import com.spms.exception.ResourceNotFoundException;
import com.spms.repository.ParkingRecordRepository;
import com.spms.repository.ParkingSlotRepository;
import com.spms.repository.VehicleRepository;
import com.spms.service.ReportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ReportServiceImpl implements ReportService {

    @Autowired
    private ParkingRecordRepository parkingRecordRepository;

    @Autowired
    private ParkingSlotRepository parkingSlotRepository;

    @Autowired
    private VehicleRepository vehicleRepository;

    @Override
    public Map<String, Object> getDailyOccupancyReport(LocalDate date) {
        LocalDateTime start = date.atStartOfDay();
        LocalDateTime end = date.atTime(LocalTime.MAX);

        List<ParkingRecord> records = parkingRecordRepository.findByExitTimeBetween(start, end);

        long totalSlots = parkingSlotRepository.count();
        long occupiedSlots = parkingSlotRepository.countByStatus("OCCUPIED");
        long availableSlots = parkingSlotRepository.countByStatus("AVAILABLE");

        Map<String, Object> report = new HashMap<>();
        report.put("date", date.toString());
        report.put("totalSlots", totalSlots);
        report.put("occupiedSlots", occupiedSlots);
        report.put("availableSlots", availableSlots);
        report.put("totalTransactionsForDay", records.size());
        report.put("occupancyRate",
                totalSlots > 0 ? String.format("%.1f%%", (occupiedSlots * 100.0 / totalSlots)) : "0%");

        return report;
    }

    @Override
    public Map<String, Object> getRevenueReport(LocalDate startDate, LocalDate endDate) {
        LocalDateTime start = startDate.atStartOfDay();
        LocalDateTime end = endDate.atTime(LocalTime.MAX);

        Double totalRevenue = parkingRecordRepository.sumRevenueByDateRange(start, end);
        List<ParkingRecord> records = parkingRecordRepository.findByExitTimeBetween(start, end);

        Map<String, Object> report = new HashMap<>();
        report.put("startDate", startDate.toString());
        report.put("endDate", endDate.toString());
        report.put("totalRevenue", totalRevenue != null ? totalRevenue : 0.0);
        report.put("totalTransactions", records.size());
        report.put("averageRevenuePerSession",
                records.isEmpty() ? 0.0
                        : String.format("%.2f", (totalRevenue != null ? totalRevenue : 0.0) / records.size()));

        return report;
    }

    @Override
    public List<ParkingRecordDTO> getParkingHistoryByVehicle(Long vehicleId) {
        if (!vehicleRepository.existsById(vehicleId)) {
            throw new ResourceNotFoundException("Vehicle not found with id: " + vehicleId);
        }
        return parkingRecordRepository.findByVehicle_VehicleId(vehicleId).stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    private ParkingRecordDTO mapToDTO(ParkingRecord r) {
        ParkingRecordDTO dto = new ParkingRecordDTO();
        dto.setRecordId(r.getRecordId());
        dto.setVehicleId(r.getVehicle().getVehicleId());
        dto.setVehicleNumber(r.getVehicle().getVehicleNumber());
        dto.setOwnerName(r.getVehicle().getOwnerName());
        dto.setSlotId(r.getParkingSlot().getSlotId());
        dto.setSlotNumber(r.getParkingSlot().getSlotNumber());
        dto.setEntryTime(r.getEntryTime());
        dto.setExitTime(r.getExitTime());
        dto.setParkingFee(r.getParkingFee());
        dto.setIsActive(r.getIsActive());
        return dto;
    }
}
