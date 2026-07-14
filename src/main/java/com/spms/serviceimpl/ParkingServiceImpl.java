package com.spms.serviceimpl;

import com.spms.dto.CheckInDTO;
import com.spms.dto.CheckOutDTO;
import com.spms.dto.ParkingRecordDTO;
import com.spms.entity.Payment;
import com.spms.entity.ParkingRecord;
import com.spms.entity.ParkingSlot;
import com.spms.entity.Vehicle;
import com.spms.exception.ResourceNotFoundException;
import com.spms.entity.ParkingRate;
import com.spms.repository.ParkingRateRepository;
import com.spms.repository.ParkingRecordRepository;
import com.spms.repository.ParkingSlotRepository;
import com.spms.repository.PaymentRepository;
import com.spms.repository.VehicleRepository;
import com.spms.service.ParkingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ParkingServiceImpl implements ParkingService {

    // Fallback flat rate, used only when no ParkingRate row exists for the vehicle's category.
    private static final double RATE_PER_HOUR = 20.0;
    private static final double MINIMUM_FEE = 10.0;

    @Autowired
    private ParkingRecordRepository parkingRecordRepository;

    @Autowired
    private VehicleRepository vehicleRepository;

    @Autowired
    private ParkingSlotRepository parkingSlotRepository;

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private ParkingRateRepository parkingRateRepository;

    @Override
    @Transactional
    public ParkingRecordDTO checkIn(CheckInDTO checkInDTO) {
        Vehicle vehicle = vehicleRepository.findByVehicleNumber(checkInDTO.getVehicleNumber())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Vehicle not registered: " + checkInDTO.getVehicleNumber()));

        // Ensure no active parking session
        parkingRecordRepository.findByVehicle_VehicleNumberAndIsActiveTrue(checkInDTO.getVehicleNumber())
                .ifPresent(r -> {
                    throw new IllegalStateException(
                            "Vehicle " + checkInDTO.getVehicleNumber() + " is already parked");
                });

        // Assign slot
        ParkingSlot slot;
        if (checkInDTO.getSlotId() != null) {
            slot = parkingSlotRepository.findById(checkInDTO.getSlotId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Slot not found: " + checkInDTO.getSlotId()));
            if (!"AVAILABLE".equals(slot.getStatus()) && !"RESERVED".equals(slot.getStatus())) {
                throw new IllegalStateException("Slot " + slot.getSlotNumber() + " is not available");
            }
        } else {
            slot = parkingSlotRepository.findFirstByStatus("AVAILABLE")
                    .orElseThrow(() -> new IllegalStateException("No available parking slots"));
        }

        slot.setStatus("OCCUPIED");
        parkingSlotRepository.save(slot);

        ParkingRecord record = new ParkingRecord();
        record.setVehicle(vehicle);
        record.setParkingSlot(slot);
        record.setEntryTime(LocalDateTime.now());
        record.setIsActive(true);

        return mapToDTO(parkingRecordRepository.save(record));
    }

    @Override
    @Transactional
    public ParkingRecordDTO checkOut(CheckOutDTO checkOutDTO) {
        ParkingRecord record = parkingRecordRepository
                .findByVehicle_VehicleNumberAndIsActiveTrue(checkOutDTO.getVehicleNumber())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No active parking session for vehicle: " + checkOutDTO.getVehicleNumber()));

        LocalDateTime exitTime = LocalDateTime.now();
        record.setExitTime(exitTime);
        record.setIsActive(false);

        // Calculate fee using the dynamic rate configured for this vehicle's category
        double fee = calculateFee(record.getVehicle().getVehicleType(), record.getEntryTime(), exitTime);
        record.setParkingFee(fee);

        // Release slot
        ParkingSlot slot = record.getParkingSlot();
        slot.setStatus("AVAILABLE");
        parkingSlotRepository.save(slot);

        ParkingRecord saved = parkingRecordRepository.save(record);

        // Auto-create payment
        Payment payment = new Payment();
        payment.setParkingRecord(saved);
        payment.setAmount(fee);
        payment.setPaymentMethod(checkOutDTO.getPaymentMethod() != null
                ? checkOutDTO.getPaymentMethod() : "Cash");
        payment.setPaymentDate(LocalDateTime.now());
        paymentRepository.save(payment);

        return mapToDTO(saved);
    }

    @Override
    public List<ParkingRecordDTO> getParkingHistory() {
        return parkingRecordRepository.findAll().stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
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

    // --- Fee Calculation ---

    private double calculateFee(String vehicleCategory, LocalDateTime entry, LocalDateTime exit) {
        long minutes = Duration.between(entry, exit).toMinutes();

        ParkingRate rate = vehicleCategory != null
                ? parkingRateRepository.findByVehicleCategoryIgnoreCase(vehicleCategory).orElse(null)
                : null;

        double hourly = rate != null ? rate.getHourlyRate() : RATE_PER_HOUR;
        double minimumFee = rate != null && rate.getMinimumFee() != null ? rate.getMinimumFee() : MINIMUM_FEE;
        double weekendMultiplier = rate != null && rate.getWeekendMultiplier() != null ? rate.getWeekendMultiplier() : 1.0;

        if (minutes <= 0) return minimumFee;

        // Daily/weekly/monthly bracket pricing when it's cheaper than pure hourly billing
        double hours = minutes / 60.0;
        double fee = hours * hourly;

        if (rate != null) {
            if (rate.getDailyRate() != null && hours >= 24) {
                double days = Math.ceil(hours / 24.0);
                fee = Math.min(fee, days * rate.getDailyRate());
            }
            if (rate.getWeeklyRate() != null && hours >= 24 * 7) {
                double weeks = Math.ceil(hours / (24.0 * 7));
                fee = Math.min(fee, weeks * rate.getWeeklyRate());
            }
            if (rate.getMonthlyRate() != null && hours >= 24 * 30) {
                double months = Math.ceil(hours / (24.0 * 30));
                fee = Math.min(fee, months * rate.getMonthlyRate());
            }
        }

        // Weekend surcharge based on entry day
        DayOfWeek entryDay = entry.getDayOfWeek();
        if ((entryDay == DayOfWeek.SATURDAY || entryDay == DayOfWeek.SUNDAY) && weekendMultiplier != 1.0) {
            fee *= weekendMultiplier;
        }

        return Math.max(fee, minimumFee);
    }

    // --- Mapper ---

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
