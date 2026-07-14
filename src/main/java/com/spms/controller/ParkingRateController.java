package com.spms.controller;

import com.spms.dto.ApiResponse;
import com.spms.dto.ParkingRateDTO;
import com.spms.service.ParkingRateService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// Read is open to any authenticated user (checkout needs to preview pricing);
// create/update/delete are ADMIN-only, enforced in SecurityConfig alongside /api/slots/**.
@RestController
@RequestMapping("/api/rates")
@CrossOrigin(origins = "*")
public class ParkingRateController {

    @Autowired
    private ParkingRateService parkingRateService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<ParkingRateDTO>>> getAllRates() {
        return ResponseEntity.ok(ApiResponse.success("Rates retrieved", parkingRateService.getAllRates()));
    }

    @GetMapping("/{category}")
    public ResponseEntity<ApiResponse<ParkingRateDTO>> getRateForCategory(@PathVariable String category) {
        return ResponseEntity.ok(ApiResponse.success("Rate retrieved", parkingRateService.getRateForCategory(category)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<ParkingRateDTO>> createRate(@Valid @RequestBody ParkingRateDTO dto) {
        ParkingRateDTO created = parkingRateService.createRate(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success("Rate created", created));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<ParkingRateDTO>> updateRate(
            @PathVariable Long id, @Valid @RequestBody ParkingRateDTO dto) {
        return ResponseEntity.ok(ApiResponse.success("Rate updated", parkingRateService.updateRate(id, dto)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteRate(@PathVariable Long id) {
        parkingRateService.deleteRate(id);
        return ResponseEntity.ok(ApiResponse.success("Rate deleted", null));
    }
}
