package com.spms.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DashboardStatsDTO {

    // --- Cards ---
    private long totalSlots;
    private long availableSlots;
    private long occupiedSlots;
    private long reservedSlots;
    private long maintenanceSlots;
    private long vehiclesParked;
    private long todayCheckIns;
    private long todayCheckOuts;
    private double todayRevenue;
    private double monthlyRevenue;
    private long activeBookings;
    private long registeredUsers;
    private long registeredVehicles;

    // --- Charts (each entry is a ready-to-plot row, e.g. {"label": "Mon", "value": 1200}) ---
    private List<Map<String, Object>> dailyRevenue;      // last 7 days
    private List<Map<String, Object>> weeklyRevenue;      // last 6 weeks
    private List<Map<String, Object>> monthlyRevenueTrend; // last 6 months
    private List<Map<String, Object>> occupancyBreakdown;  // by status
    private List<Map<String, Object>> vehicleTypeDistribution;
    private List<Map<String, Object>> peakHours;           // check-ins by hour of day
    private List<Map<String, Object>> bookingTrend;        // last 7 days
}
