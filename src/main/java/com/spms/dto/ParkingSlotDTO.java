package com.spms.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ParkingSlotDTO {

    private Long slotId;

    @NotBlank(message = "Slot number is required")
    private String slotNumber;

    private String slotType;

    private String status;

    private Integer floorNumber;

    private String category;
}
