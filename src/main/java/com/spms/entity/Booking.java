package com.spms.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "bookings")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Booking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "booking_id")
    private Long bookingId;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "vehicle_id", nullable = false)
    private Vehicle vehicle;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "slot_id", nullable = false)
    private ParkingSlot parkingSlot;

    @Column(name = "booking_time", nullable = false)
    private LocalDateTime bookingTime;

    @Column(name = "booking_status", nullable = false, length = 15)
    private String bookingStatus = "CONFIRMED"; // CONFIRMED / CANCELLED / COMPLETED

    @Column(name = "qr_code", unique = true, length = 40)
    private String qrCode; // opaque token scanned at entry/exit gates

    @Column(name = "expires_at")
    private LocalDateTime expiresAt; // auto-cancel if not checked in by this time

    @PrePersist
    public void prePersist() {
        if (bookingTime == null) {
            bookingTime = LocalDateTime.now();
        }
        if (qrCode == null) {
            qrCode = java.util.UUID.randomUUID().toString();
        }
    }
}
