package com.spms.controller;

import com.spms.dto.ApiResponse;
import com.spms.dto.CheckInDTO;
import com.spms.dto.CheckOutDTO;
import com.spms.dto.ParkingRecordDTO;
import com.spms.exception.ResourceNotFoundException;
import com.spms.repository.ParkingRecordRepository;
import com.spms.service.ParkingService;
import com.spms.service.ReceiptService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/parking")
@CrossOrigin(origins = "*")
public class ParkingController {

    @Autowired
    private ParkingService parkingService;

    @Autowired
    private ReceiptService receiptService;

    @Autowired
    private ParkingRecordRepository parkingRecordRepository;

    private boolean isAdmin(Authentication auth) {
        return auth.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(a -> a.equals("ROLE_ADMIN"));
    }

    // GET /api/parking/receipt/{recordId} — Download the PDF receipt for a completed
    // parking session. ADMIN can fetch any; USER only for their own vehicle's record.
    @GetMapping("/receipt/{recordId}")
    public ResponseEntity<byte[]> downloadReceipt(@PathVariable Long recordId, Authentication authentication) {
        var record = parkingRecordRepository.findById(recordId)
                .orElseThrow(() -> new ResourceNotFoundException("Parking record not found with id: " + recordId));

        boolean owns = record.getVehicle().getOwner() != null
                && authentication.getName().equals(record.getVehicle().getOwner().getUsername());
        if (!isAdmin(authentication) && !owns) {
            throw new AccessDeniedException("You can only download receipts for your own vehicles");
        }

        byte[] pdf = receiptService.generateReceiptPdf(recordId);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=receipt-" + recordId + ".pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf);
    }

    // POST /api/parking/checkin — Record vehicle check-in
    @PostMapping("/checkin")
    public ResponseEntity<ApiResponse<ParkingRecordDTO>> checkIn(
            @RequestBody CheckInDTO checkInDTO) {
        ParkingRecordDTO record = parkingService.checkIn(checkInDTO);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Vehicle checked in successfully", record));
    }

    // POST /api/parking/checkout — Process vehicle checkout
    @PostMapping("/checkout")
    public ResponseEntity<ApiResponse<ParkingRecordDTO>> checkOut(
            @RequestBody CheckOutDTO checkOutDTO) {
        ParkingRecordDTO record = parkingService.checkOut(checkOutDTO);
        return ResponseEntity.ok(ApiResponse.success("Vehicle checked out successfully", record));
    }

    // GET /api/parking/history — View all parking history
    @GetMapping("/history")
    public ResponseEntity<ApiResponse<List<ParkingRecordDTO>>> getParkingHistory() {
        return ResponseEntity.ok(
                ApiResponse.success("Parking history retrieved", parkingService.getParkingHistory()));
    }

    // GET /api/parking/history/vehicle/{vehicleId} — History by vehicle
    @GetMapping("/history/vehicle/{vehicleId}")
    public ResponseEntity<ApiResponse<List<ParkingRecordDTO>>> getHistoryByVehicle(
            @PathVariable Long vehicleId) {
        return ResponseEntity.ok(ApiResponse.success("Vehicle parking history retrieved",
                parkingService.getParkingHistoryByVehicle(vehicleId)));
    }
}
