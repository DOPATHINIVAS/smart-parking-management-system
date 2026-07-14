package com.spms.controller;

import com.spms.dto.ApiResponse;
import com.spms.dto.BookingDTO;
import com.spms.service.BookingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/bookings")
@CrossOrigin(origins = "*")
public class BookingController {

    @Autowired
    private BookingService bookingService;

    private boolean isAdmin(Authentication auth) {
        return auth.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(a -> a.equals("ROLE_ADMIN"));
    }

    // GET /api/bookings — ADMIN sees all bookings; USER sees only bookings for their own vehicles
    @GetMapping
    public ResponseEntity<ApiResponse<List<BookingDTO>>> getAllBookings(Authentication authentication) {
        List<BookingDTO> bookings = isAdmin(authentication)
                ? bookingService.getAllBookings()
                : bookingService.getBookingsForOwner(authentication.getName());
        return ResponseEntity.ok(
                ApiResponse.success("Bookings retrieved", bookings));
    }

    // GET /api/bookings/{id} — Get booking by ID
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<BookingDTO>> getBookingById(@PathVariable Long id) {
        return ResponseEntity.ok(
                ApiResponse.success("Booking retrieved", bookingService.getBookingById(id)));
    }

    // POST /api/bookings — Create new booking
    @PostMapping
    public ResponseEntity<ApiResponse<BookingDTO>> createBooking(
            @RequestBody BookingDTO bookingDTO) {
        BookingDTO created = bookingService.createBooking(bookingDTO);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Booking created successfully", created));
    }

    // PUT /api/bookings/{id} — Update booking status
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<BookingDTO>> updateBooking(
            @PathVariable Long id,
            @RequestBody BookingDTO bookingDTO) {
        BookingDTO updated = bookingService.updateBookingStatus(id, bookingDTO);
        return ResponseEntity.ok(ApiResponse.success("Booking updated successfully", updated));
    }

    // DELETE /api/bookings/{id} — Cancel booking
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> cancelBooking(@PathVariable Long id) {
        bookingService.cancelBooking(id);
        return ResponseEntity.ok(ApiResponse.success("Booking cancelled successfully", null));
    }

    // PUT /api/bookings/{id}/extend?minutes=30 — Push back the auto-cancel timer
    @PutMapping("/{id}/extend")
    public ResponseEntity<ApiResponse<BookingDTO>> extendBooking(
            @PathVariable Long id, @RequestParam(defaultValue = "30") int minutes) {
        return ResponseEntity.ok(ApiResponse.success("Booking extended", bookingService.extendBooking(id, minutes)));
    }

    // GET /api/bookings/{id}/qrcode — PNG QR code for this booking's ticket
    @GetMapping(value = "/{id}/qrcode", produces = org.springframework.http.MediaType.IMAGE_PNG_VALUE)
    public ResponseEntity<byte[]> getBookingQrCode(@PathVariable Long id) {
        BookingDTO booking = bookingService.getBookingById(id);
        try {
            byte[] png = com.spms.util.QrCodeUtil.generatePng(booking.getQrCode(), 260);
            return ResponseEntity.ok().body(png);
        } catch (Exception e) {
            throw new RuntimeException("Failed to generate booking QR code", e);
        }
    }

    // GET /api/bookings/scan/{code} — Look up a booking by its scanned QR payload
    // (used at entry/exit gates during check-in/check-out)
    @GetMapping("/scan/{code}")
    public ResponseEntity<ApiResponse<BookingDTO>> scanQrCode(@PathVariable String code) {
        return ResponseEntity.ok(ApiResponse.success("Booking found", bookingService.getBookingByQrCode(code)));
    }
}
