package com.spms.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ParkingRateDTO {

    private Long rateId;

    @NotBlank(message = "Vehicle category is required")
    private String vehicleCategory;

    @NotNull(message = "Hourly rate is required")
    private Double hourlyRate;

    private Double dailyRate;
    private Double weeklyRate;
    private Double monthlyRate;
    private Double nightRate;
    private Double weekendMultiplier;
    private Double minimumFee;
}
