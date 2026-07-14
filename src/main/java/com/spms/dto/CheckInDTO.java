package com.spms.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CheckInDTO {
    private String vehicleNumber;
    private Long slotId; // optional — auto-assigned if null
}
