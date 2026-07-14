package com.spms.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BookingDTO {

    private Long bookingId;
    private Long vehicleId;
    private Long slotId;
    private LocalDateTime bookingTime;
    private String bookingStatus;

    // Response fields
    private String vehicleNumber;
    private String slotNumber;
    private String qrCode;
    private LocalDateTime expiresAt;
}
