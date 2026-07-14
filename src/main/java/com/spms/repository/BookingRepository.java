package com.spms.repository;

import com.spms.entity.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {

    List<Booking> findByVehicle_VehicleId(Long vehicleId);

    List<Booking> findByBookingStatus(String status);

    List<Booking> findByParkingSlot_SlotId(Long slotId);

    Optional<Booking> findByQrCode(String qrCode);

    List<Booking> findByBookingStatusAndExpiresAtBefore(String status, LocalDateTime now);
}
