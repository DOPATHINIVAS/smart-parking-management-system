package com.spms.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ParkingRecordDTO {

    private Long recordId;
    private Long vehicleId;
    private String vehicleNumber;
    private String ownerName;
    private Long slotId;
    private String slotNumber;
    private LocalDateTime entryTime;
    private LocalDateTime exitTime;
    private Double parkingFee;
    private Boolean isActive;
}
