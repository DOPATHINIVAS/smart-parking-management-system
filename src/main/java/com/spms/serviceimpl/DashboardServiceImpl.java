package com.spms.serviceimpl;

import com.spms.dto.DashboardStatsDTO;
import com.spms.entity.ParkingRecord;
import com.spms.entity.Role;
import com.spms.entity.Vehicle;
import com.spms.repository.BookingRepository;
import com.spms.repository.ParkingRecordRepository;
import com.spms.repository.ParkingSlotRepository;
import com.spms.repository.UserRepository;
import com.spms.repository.VehicleRepository;
import com.spms.service.DashboardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class DashboardServiceImpl implements DashboardService {

    private static final DateTimeFormatter DAY_LABEL = DateTimeFormatter.ofPattern("EEE d");
    private static final DateTimeFormatter MONTH_LABEL = DateTimeFormatter.ofPattern("MMM yyyy");

    @Autowired
    private ParkingSlotRepository parkingSlotRepository;

    @Autowired
    private ParkingRecordRepository parkingRecordRepository;

    @Autowired
    private VehicleRepository vehicleRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private BookingRepository bookingRepository;

    @Override
    public DashboardStatsDTO getStats() {
        LocalDate today = LocalDate.now();
        LocalDateTime startOfToday = today.atStartOfDay();
        LocalDateTime startOfTomorrow = today.plusDays(1).atStartOfDay();
        LocalDateTime startOfMonth = today.withDayOfMonth(1).atStartOfDay();

        long totalSlots = parkingSlotRepository.count();
        long availableSlots = parkingSlotRepository.countByStatus("AVAILABLE");
        long occupiedSlots = parkingSlotRepository.countByStatus("OCCUPIED");
        long reservedSlots = parkingSlotRepository.countByStatus("RESERVED");
        long maintenanceSlots = parkingSlotRepository.countByStatus("MAINTENANCE");

        long vehiclesParked = parkingRecordRepository.findByIsActiveTrue().size();
        long todayCheckIns = parkingRecordRepository.countByEntryTimeBetween(startOfToday, startOfTomorrow);
        long todayCheckOuts = parkingRecordRepository.countByExitTimeBetween(startOfToday, startOfTomorrow);

        Double todayRevenueRaw = parkingRecordRepository.sumRevenueByDateRange(startOfToday, startOfTomorrow);
        Double monthlyRevenueRaw = parkingRecordRepository.sumRevenueByDateRange(startOfMonth, startOfTomorrow);
        double todayRevenue = todayRevenueRaw != null ? todayRevenueRaw : 0.0;
        double monthlyRevenue = monthlyRevenueRaw != null ? monthlyRevenueRaw : 0.0;

        long activeBookings = bookingRepository.findByBookingStatus("CONFIRMED").size();
        long registeredUsers = userRepository.countByRole(Role.USER);
        long registeredVehicles = vehicleRepository.count();

        List<ParkingRecord> allRecords = parkingRecordRepository.findAll();
        List<Vehicle> allVehicles = vehicleRepository.findAll();

        return new DashboardStatsDTO(
                totalSlots, availableSlots, occupiedSlots, reservedSlots, maintenanceSlots,
                vehiclesParked, todayCheckIns, todayCheckOuts, todayRevenue, monthlyRevenue,
                activeBookings, registeredUsers, registeredVehicles,
                dailyRevenueLast7Days(allRecords, today),
                weeklyRevenueLast6Weeks(allRecords, today),
                monthlyRevenueLast6Months(allRecords, today),
                occupancyBreakdown(availableSlots, occupiedSlots, reservedSlots, maintenanceSlots),
                vehicleTypeDistribution(allVehicles),
                peakHours(allRecords),
                bookingTrendLast7Days(today)
        );
    }

    private List<Map<String, Object>> dailyRevenueLast7Days(List<ParkingRecord> records, LocalDate today) {
        List<Map<String, Object>> series = new ArrayList<>();
        for (int i = 6; i >= 0; i--) {
            LocalDate day = today.minusDays(i);
            double revenue = records.stream()
                    .filter(r -> r.getExitTime() != null && r.getExitTime().toLocalDate().isEqual(day))
                    .mapToDouble(r -> r.getParkingFee() != null ? r.getParkingFee() : 0.0)
                    .sum();
            series.add(row(day.format(DAY_LABEL), revenue));
        }
        return series;
    }

    private List<Map<String, Object>> weeklyRevenueLast6Weeks(List<ParkingRecord> records, LocalDate today) {
        List<Map<String, Object>> series = new ArrayList<>();
        for (int i = 5; i >= 0; i--) {
            LocalDate weekEnd = today.minusWeeks(i);
            LocalDate weekStart = weekEnd.minusDays(6);
            double revenue = records.stream()
                    .filter(r -> r.getExitTime() != null
                            && !r.getExitTime().toLocalDate().isBefore(weekStart)
                            && !r.getExitTime().toLocalDate().isAfter(weekEnd))
                    .mapToDouble(r -> r.getParkingFee() != null ? r.getParkingFee() : 0.0)
                    .sum();
            series.add(row(weekStart.format(DAY_LABEL) + " - " + weekEnd.format(DAY_LABEL), revenue));
        }
        return series;
    }

    private List<Map<String, Object>> monthlyRevenueLast6Months(List<ParkingRecord> records, LocalDate today) {
        List<Map<String, Object>> series = new ArrayList<>();
        for (int i = 5; i >= 0; i--) {
            LocalDate month = today.minusMonths(i).withDayOfMonth(1);
            double revenue = records.stream()
                    .filter(r -> r.getExitTime() != null
                            && r.getExitTime().toLocalDate().getMonthValue() == month.getMonthValue()
                            && r.getExitTime().toLocalDate().getYear() == month.getYear())
                    .mapToDouble(r -> r.getParkingFee() != null ? r.getParkingFee() : 0.0)
                    .sum();
            series.add(row(month.format(MONTH_LABEL), revenue));
        }
        return series;
    }

    private List<Map<String, Object>> occupancyBreakdown(long available, long occupied, long reserved, long maintenance) {
        List<Map<String, Object>> series = new ArrayList<>();
        series.add(row("Available", available));
        series.add(row("Occupied", occupied));
        series.add(row("Reserved", reserved));
        series.add(row("Maintenance", maintenance));
        return series;
    }

    private List<Map<String, Object>> vehicleTypeDistribution(List<Vehicle> vehicles) {
        Map<String, Long> counts = vehicles.stream()
                .collect(Collectors.groupingBy(
                        v -> v.getVehicleType() == null ? "Unknown" : v.getVehicleType(),
                        LinkedHashMap::new, Collectors.counting()));
        List<Map<String, Object>> series = new ArrayList<>();
        counts.forEach((type, count) -> series.add(row(type, count)));
        return series;
    }

    private List<Map<String, Object>> peakHours(List<ParkingRecord> records) {
        Map<Integer, Long> hourly = records.stream()
                .filter(r -> r.getEntryTime() != null)
                .collect(Collectors.groupingBy(r -> r.getEntryTime().getHour(), Collectors.counting()));
        List<Map<String, Object>> series = new ArrayList<>();
        for (int hour = 0; hour < 24; hour++) {
            series.add(row(String.format("%02d:00", hour), hourly.getOrDefault(hour, 0L)));
        }
        return series;
    }

    private List<Map<String, Object>> bookingTrendLast7Days(LocalDate today) {
        List<Map<String, Object>> series = new ArrayList<>();
        List<com.spms.entity.Booking> allBookings = bookingRepository.findAll();
        for (int i = 6; i >= 0; i--) {
            LocalDate day = today.minusDays(i);
            long count = allBookings.stream()
                    .filter(b -> b.getBookingTime() != null && b.getBookingTime().toLocalDate().isEqual(day))
                    .count();
            series.add(row(day.format(DAY_LABEL), count));
        }
        return series;
    }

    private Map<String, Object> row(String label, Object value) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("label", label);
        m.put("value", value);
        return m;
    }
}
