package com.spms.controller;

import com.spms.dto.ApiResponse;
import com.spms.dto.ParkingSlotDTO;
import com.spms.service.ParkingSlotService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/slots")
@CrossOrigin(origins = "*")
public class ParkingSlotController {

    @Autowired
    private ParkingSlotService parkingSlotService;

    // GET /api/slots — List all parking slots
    @GetMapping
    public ResponseEntity<ApiResponse<List<ParkingSlotDTO>>> getAllSlots() {
        return ResponseEntity.ok(
                ApiResponse.success("All slots retrieved", parkingSlotService.getAllSlots()));
    }

    // GET /api/slots/available — Get available slots only
    @GetMapping("/available")
    public ResponseEntity<ApiResponse<List<ParkingSlotDTO>>> getAvailableSlots() {
        return ResponseEntity.ok(
                ApiResponse.success("Available slots retrieved", parkingSlotService.getAvailableSlots()));
    }

    // GET /api/slots/{id} — Get slot by ID
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ParkingSlotDTO>> getSlotById(@PathVariable Long id) {
        return ResponseEntity.ok(
                ApiResponse.success("Slot retrieved", parkingSlotService.getSlotById(id)));
    }

    // POST /api/slots — Create new parking slot
    @PostMapping
    public ResponseEntity<ApiResponse<ParkingSlotDTO>> createSlot(
            @Valid @RequestBody ParkingSlotDTO slotDTO) {
        ParkingSlotDTO created = parkingSlotService.createSlot(slotDTO);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Parking slot created successfully", created));
    }

    // PUT /api/slots/{id} — Update slot information
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<ParkingSlotDTO>> updateSlot(
            @PathVariable Long id,
            @RequestBody ParkingSlotDTO slotDTO) {
        ParkingSlotDTO updated = parkingSlotService.updateSlot(id, slotDTO);
        return ResponseEntity.ok(ApiResponse.success("Slot updated successfully", updated));
    }

    // DELETE /api/slots/{id} — Remove parking slot
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteSlot(@PathVariable Long id) {
        parkingSlotService.deleteSlot(id);
        return ResponseEntity.ok(ApiResponse.success("Slot deleted successfully", null));
    }
}
