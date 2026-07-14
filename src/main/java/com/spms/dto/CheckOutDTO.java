package com.spms.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CheckOutDTO {
    private String vehicleNumber;
    private String paymentMethod; // Cash / Card / UPI / Online
}
