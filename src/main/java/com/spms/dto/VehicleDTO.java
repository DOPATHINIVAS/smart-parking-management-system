package com.spms.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class VehicleDTO {

    private Long vehicleId;

    @NotBlank(message = "Vehicle number is required")
    private String vehicleNumber;

    @NotBlank(message = "Owner name is required")
    private String ownerName;

    private String phoneNumber;

    @NotBlank(message = "Vehicle type is required")
    private String vehicleType;

    // Read-only: username of the account that owns this vehicle (null for
    // vehicles added manually by an admin without a linked account).
    private String ownerUsername;
}
