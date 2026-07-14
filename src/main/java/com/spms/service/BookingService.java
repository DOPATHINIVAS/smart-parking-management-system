package com.spms.service;

import com.spms.dto.BookingDTO;

import java.util.List;

public interface BookingService {

    BookingDTO createBooking(BookingDTO bookingDTO);

    BookingDTO getBookingById(Long id);

    List<BookingDTO> getAllBookings();

    List<BookingDTO> getBookingsForOwner(String ownerUsername);

    BookingDTO updateBookingStatus(Long id, BookingDTO bookingDTO);

    void cancelBooking(Long id);

    BookingDTO getBookingByQrCode(String qrCode);

    BookingDTO extendBooking(Long id, int additionalMinutes);

    // Called by the scheduled auto-cancel job; releases slots for bookings whose
    // hold expired without a check-in.
    void autoCancelExpiredBookings();
}
