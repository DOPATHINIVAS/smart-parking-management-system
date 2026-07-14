package com.spms.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "parking_rates")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ParkingRate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "rate_id")
    private Long rateId;

    // Matches Vehicle.vehicleType / ParkingSlot.category (BIKE, CAR, SUV, EV, ...)
    @Column(name = "vehicle_category", nullable = false, unique = true, length = 30)
    private String vehicleCategory;

    @Column(name = "hourly_rate", nullable = false)
    private Double hourlyRate = 20.0;

    @Column(name = "daily_rate")
    private Double dailyRate = 150.0;

    @Column(name = "weekly_rate")
    private Double weeklyRate = 900.0;

    @Column(name = "monthly_rate")
    private Double monthlyRate = 3000.0;

    @Column(name = "night_rate")
    private Double nightRate; // flat rate for entries parked overnight (10pm-6am window), optional

    @Column(name = "weekend_multiplier")
    private Double weekendMultiplier = 1.0; // e.g. 1.2 = +20% on Sat/Sun

    @Column(name = "minimum_fee")
    private Double minimumFee = 10.0;
}
