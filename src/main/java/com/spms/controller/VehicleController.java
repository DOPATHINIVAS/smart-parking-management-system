package com.spms.controller;

import com.spms.dto.ApiResponse;
import com.spms.dto.VehicleDTO;
import com.spms.service.VehicleService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/vehicles")
@CrossOrigin(origins = "*")
public class VehicleController {

    @Autowired
    private VehicleService vehicleService;

    private boolean isAdmin(Authentication auth) {
        return auth.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(a -> a.equals("ROLE_ADMIN"));
    }

    // GET /api/vehicles — ADMIN sees all (optionally filtered by owner name),
    // USER only ever sees their own vehicles regardless of query params.
    @GetMapping
    public ResponseEntity<ApiResponse<List<VehicleDTO>>> getAllVehicles(
            @RequestParam(required = false) String owner,
            Authentication authentication) {

        List<VehicleDTO> vehicles;
        if (isAdmin(authentication)) {
            vehicles = (owner != null && !owner.isBlank())
                    ? vehicleService.searchVehiclesByOwner(owner)
                    : vehicleService.getAllVehicles();
        } else {
            vehicles = vehicleService.getVehiclesForOwner(authentication.getName());
        }

        return ResponseEntity.ok(ApiResponse.success("Vehicles retrieved successfully", vehicles));
    }

    // GET /api/vehicles/{id} — Get vehicle by ID (own vehicle for USER, any for ADMIN)
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<VehicleDTO>> getVehicleById(
            @PathVariable Long id, Authentication authentication) {
        VehicleDTO vehicle = vehicleService.getVehicleById(id, authentication.getName(), isAdmin(authentication));
        return ResponseEntity.ok(ApiResponse.success("Vehicle retrieved successfully", vehicle));
    }

    // GET /api/vehicles/search?query=... — Advanced search across vehicle number,
    // owner name, and phone number in one box. USER is always scoped to their own vehicles.
    @GetMapping("/search")
    public ResponseEntity<ApiResponse<List<VehicleDTO>>> searchVehicles(
            @RequestParam(required = false) String query, Authentication authentication) {
        List<VehicleDTO> results = vehicleService.searchVehicles(query, authentication.getName(), isAdmin(authentication));
        return ResponseEntity.ok(ApiResponse.success("Search results retrieved", results));
    }

    // GET /api/vehicles/number/{vehicleNumber} — Get vehicle by number
    @GetMapping("/number/{vehicleNumber}")
    public ResponseEntity<ApiResponse<VehicleDTO>> getVehicleByNumber(
            @PathVariable String vehicleNumber) {
        VehicleDTO vehicle = vehicleService.getVehicleByNumber(vehicleNumber);
        return ResponseEntity.ok(ApiResponse.success("Vehicle retrieved successfully", vehicle));
    }

    // POST /api/vehicles — Register new vehicle. USER registers it under their
    // own account; ADMIN can register a walk-in vehicle with no linked account.
    @PostMapping
    public ResponseEntity<ApiResponse<VehicleDTO>> registerVehicle(
            @Valid @RequestBody VehicleDTO vehicleDTO, Authentication authentication) {
        String ownerUsername = isAdmin(authentication) ? null : authentication.getName();
        VehicleDTO registered = vehicleService.registerVehicle(vehicleDTO, ownerUsername);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Vehicle registered successfully", registered));
    }

    // PUT /api/vehicles/{id} — Update vehicle details (own vehicle for USER, any for ADMIN)
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<VehicleDTO>> updateVehicle(
            @PathVariable Long id,
            @Valid @RequestBody VehicleDTO vehicleDTO,
            Authentication authentication) {
        VehicleDTO updated = vehicleService.updateVehicle(
                id, vehicleDTO, authentication.getName(), isAdmin(authentication));
        return ResponseEntity.ok(ApiResponse.success("Vehicle updated successfully", updated));
    }

    // DELETE /api/vehicles/{id} — Remove vehicle record (own vehicle for USER, any for ADMIN)
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteVehicle(
            @PathVariable Long id, Authentication authentication) {
        vehicleService.deleteVehicle(id, authentication.getName(), isAdmin(authentication));
        return ResponseEntity.ok(ApiResponse.success("Vehicle deleted successfully", null));
    }
}
