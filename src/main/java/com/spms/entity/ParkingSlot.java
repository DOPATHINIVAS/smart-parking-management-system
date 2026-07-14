package com.spms.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "parking_slots")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ParkingSlot {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "slot_id")
    private Long slotId;

    @NotBlank(message = "Slot number is required")
    @Column(name = "slot_number", unique = true, nullable = false, length = 10)
    private String slotNumber; // e.g., A-01

    @Column(name = "slot_type", length = 20)
    private String slotType; // Standard, Compact, Handicapped

    @Column(name = "status", nullable = false, length = 15)
    private String status = "AVAILABLE"; // AVAILABLE / OCCUPIED / RESERVED / MAINTENANCE / BLOCKED

    @Column(name = "floor_number", nullable = false)
    private Integer floorNumber = 1;

    @Column(name = "category", length = 20)
    private String category = "CAR"; // BIKE / CAR / SUV / EV / HANDICAPPED / VIP / STAFF / VISITOR
}
