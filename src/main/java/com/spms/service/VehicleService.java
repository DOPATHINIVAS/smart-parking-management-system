package com.spms.service;

import com.spms.dto.VehicleDTO;

import java.util.List;

public interface VehicleService {

    // ownerUsername is the account registering the vehicle; null when an
    // ADMIN adds a walk-in vehicle that isn't tied to a user account.
    VehicleDTO registerVehicle(VehicleDTO vehicleDTO, String ownerUsername);

    // Ownership-checked lookup: USER can only fetch their own vehicle, ADMIN can fetch any.
    VehicleDTO getVehicleById(Long id, String requesterUsername, boolean isAdmin);

    VehicleDTO getVehicleByNumber(String vehicleNumber);

    List<VehicleDTO> getAllVehicles();

    List<VehicleDTO> getVehiclesForOwner(String ownerUsername);

    List<VehicleDTO> searchVehiclesByOwner(String ownerName);

    // Advanced search across vehicle number / owner name / phone number in one query.
    // ADMIN sees matches across all vehicles; USER only ever sees their own.
    List<VehicleDTO> searchVehicles(String query, String requesterUsername, boolean isAdmin);

    VehicleDTO updateVehicle(Long id, VehicleDTO vehicleDTO, String requesterUsername, boolean isAdmin);

    void deleteVehicle(Long id, String requesterUsername, boolean isAdmin);
}
