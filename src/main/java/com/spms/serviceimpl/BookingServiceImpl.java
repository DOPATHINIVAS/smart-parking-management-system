package com.spms.serviceimpl;

import com.spms.dto.BookingDTO;
import com.spms.entity.Booking;
import com.spms.entity.ParkingSlot;
import com.spms.entity.Vehicle;
import com.spms.exception.ResourceNotFoundException;
import com.spms.repository.BookingRepository;
import com.spms.repository.ParkingSlotRepository;
import com.spms.repository.VehicleRepository;
import com.spms.service.BookingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class BookingServiceImpl implements BookingService {

    // A reserved slot is auto-released if the vehicle isn't checked in within this window.
    private static final int DEFAULT_HOLD_MINUTES = 30;

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private VehicleRepository vehicleRepository;

    @Autowired
    private ParkingSlotRepository parkingSlotRepository;

    @Override
    @Transactional
    public BookingDTO createBooking(BookingDTO bookingDTO) {
        Vehicle vehicle = vehicleRepository.findById(bookingDTO.getVehicleId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Vehicle not found with id: " + bookingDTO.getVehicleId()));

        ParkingSlot slot = parkingSlotRepository.findById(bookingDTO.getSlotId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Parking slot not found with id: " + bookingDTO.getSlotId()));

        if (!"AVAILABLE".equals(slot.getStatus())) {
            throw new IllegalStateException("Slot " + slot.getSlotNumber() + " is not available");
        }

        // Reserve the slot
        slot.setStatus("RESERVED");
        parkingSlotRepository.save(slot);

        Booking booking = new Booking();
        booking.setVehicle(vehicle);
        booking.setParkingSlot(slot);
        booking.setBookingTime(LocalDateTime.now());
        booking.setBookingStatus("CONFIRMED");
        booking.setExpiresAt(LocalDateTime.now().plusMinutes(DEFAULT_HOLD_MINUTES));

        return mapToDTO(bookingRepository.save(booking));
    }

    @Override
    public BookingDTO getBookingById(Long id) {
        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found with id: " + id));
        return mapToDTO(booking);
    }

    @Override
    public List<BookingDTO> getAllBookings() {
        return bookingRepository.findAll().stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<BookingDTO> getBookingsForOwner(String ownerUsername) {
        return bookingRepository.findAll().stream()
                .filter(b -> b.getVehicle().getOwner() != null
                        && ownerUsername.equals(b.getVehicle().getOwner().getUsername()))
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public BookingDTO updateBookingStatus(Long id, BookingDTO bookingDTO) {
        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found with id: " + id));
        booking.setBookingStatus(bookingDTO.getBookingStatus());
        return mapToDTO(bookingRepository.save(booking));
    }

    @Override
    @Transactional
    public void cancelBooking(Long id) {
        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found with id: " + id));

        if ("CANCELLED".equals(booking.getBookingStatus())) {
            throw new IllegalStateException("Booking is already cancelled");
        }

        booking.setBookingStatus("CANCELLED");

        // Release the slot back to AVAILABLE
        ParkingSlot slot = booking.getParkingSlot();
        if ("RESERVED".equals(slot.getStatus())) {
            slot.setStatus("AVAILABLE");
            parkingSlotRepository.save(slot);
        }

        bookingRepository.save(booking);
    }

    @Override
    public BookingDTO getBookingByQrCode(String qrCode) {
        Booking booking = bookingRepository.findByQrCode(qrCode)
                .orElseThrow(() -> new ResourceNotFoundException("No booking found for this QR code"));
        return mapToDTO(booking);
    }

    @Override
    @Transactional
    public BookingDTO extendBooking(Long id, int additionalMinutes) {
        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found with id: " + id));
        if (!"CONFIRMED".equals(booking.getBookingStatus())) {
            throw new IllegalStateException("Only a confirmed booking can be extended");
        }
        LocalDateTime base = booking.getExpiresAt() != null ? booking.getExpiresAt() : LocalDateTime.now();
        booking.setExpiresAt(base.plusMinutes(additionalMinutes));
        return mapToDTO(bookingRepository.save(booking));
    }

    @Override
    @Transactional
    public void autoCancelExpiredBookings() {
        List<Booking> expired = bookingRepository
                .findByBookingStatusAndExpiresAtBefore("CONFIRMED", LocalDateTime.now());
        for (Booking booking : expired) {
            booking.setBookingStatus("CANCELLED");
            ParkingSlot slot = booking.getParkingSlot();
            if ("RESERVED".equals(slot.getStatus())) {
                slot.setStatus("AVAILABLE");
                parkingSlotRepository.save(slot);
            }
            bookingRepository.save(booking);
        }
    }

    // --- Mapper ---

    private BookingDTO mapToDTO(Booking b) {
        BookingDTO dto = new BookingDTO();
        dto.setBookingId(b.getBookingId());
        dto.setVehicleId(b.getVehicle().getVehicleId());
        dto.setVehicleNumber(b.getVehicle().getVehicleNumber());
        dto.setSlotId(b.getParkingSlot().getSlotId());
        dto.setSlotNumber(b.getParkingSlot().getSlotNumber());
        dto.setBookingTime(b.getBookingTime());
        dto.setBookingStatus(b.getBookingStatus());
        dto.setQrCode(b.getQrCode());
        dto.setExpiresAt(b.getExpiresAt());
        return dto;
    }
}
