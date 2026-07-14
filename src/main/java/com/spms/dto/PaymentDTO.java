package com.spms.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PaymentDTO {

    private Long paymentId;
    private Long recordId;
    private Double amount;
    private String paymentMethod;
    private LocalDateTime paymentDate;

    // Response fields (for a clearer payment detail view)
    private String vehicleNumber;
    private String ownerName;
    private String slotNumber;
    private LocalDateTime entryTime;
    private LocalDateTime exitTime;
}
