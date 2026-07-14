package com.spms.serviceimpl;

import com.spms.dto.VehicleDTO;
import com.spms.entity.User;
import com.spms.entity.Vehicle;
import com.spms.exception.ResourceAlreadyExistsException;
import com.spms.exception.ResourceNotFoundException;
import com.spms.repository.UserRepository;
import com.spms.repository.VehicleRepository;
import com.spms.service.VehicleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class VehicleServiceImpl implements VehicleService {

    @Autowired
    private VehicleRepository vehicleRepository;

    @Autowired
    private UserRepository userRepository;

    @Override
    public VehicleDTO registerVehicle(VehicleDTO vehicleDTO, String ownerUsername) {
        if (vehicleRepository.existsByVehicleNumber(vehicleDTO.getVehicleNumber())) {
            throw new ResourceAlreadyExistsException(
                    "Vehicle with number " + vehicleDTO.getVehicleNumber() + " already exists");
        }
        Vehicle vehicle = mapToEntity(vehicleDTO);

        if (ownerUsername != null) {
            User owner = userRepository.findByUsername(ownerUsername)
                    .orElseThrow(() -> new ResourceNotFoundException("User not found: " + ownerUsername));
            vehicle.setOwner(owner);
            // Default owner name/phone from the account if the form left them blank
            if (vehicle.getOwnerName() == null || vehicle.getOwnerName().isBlank()) {
                vehicle.setOwnerName(owner.getFullName());
            }
            if ((vehicle.getPhoneNumber() == null || vehicle.getPhoneNumber().isBlank())
                    && owner.getPhoneNumber() != null) {
                vehicle.setPhoneNumber(owner.getPhoneNumber());
            }
        }

        Vehicle saved = vehicleRepository.save(vehicle);
        return mapToDTO(saved);
    }

    @Override
    public VehicleDTO getVehicleById(Long id, String requesterUsername, boolean isAdmin) {
        Vehicle vehicle = vehicleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found with id: " + id));
        assertCanAccess(vehicle, requesterUsername, isAdmin);
        return mapToDTO(vehicle);
    }

    @Override
    public VehicleDTO getVehicleByNumber(String vehicleNumber) {
        Vehicle vehicle = vehicleRepository.findByVehicleNumber(vehicleNumber)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Vehicle not found with number: " + vehicleNumber));
        return mapToDTO(vehicle);
    }

    @Override
    public List<VehicleDTO> getAllVehicles() {
        return vehicleRepository.findAll().stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<VehicleDTO> getVehiclesForOwner(String ownerUsername) {
        return vehicleRepository.findAll().stream()
                .filter(v -> v.getOwner() != null && ownerUsername.equals(v.getOwner().getUsername()))
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<VehicleDTO> searchVehiclesByOwner(String ownerName) {
        return vehicleRepository.findByOwnerNameContainingIgnoreCase(ownerName).stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<VehicleDTO> searchVehicles(String query, String requesterUsername, boolean isAdmin) {
        String q = query == null ? "" : query.trim();
        List<Vehicle> matches = q.isEmpty()
                ? vehicleRepository.findAll()
                : vehicleRepository
                    .findByVehicleNumberContainingIgnoreCaseOrOwnerNameContainingIgnoreCaseOrPhoneNumberContainingIgnoreCase(
                            q, q, q);

        return matches.stream()
                .filter(v -> isAdmin || (v.getOwner() != null && requesterUsername.equals(v.getOwner().getUsername())))
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public VehicleDTO updateVehicle(Long id, VehicleDTO vehicleDTO, String requesterUsername, boolean isAdmin) {
        Vehicle vehicle = vehicleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found with id: " + id));
        assertCanAccess(vehicle, requesterUsername, isAdmin);

        // Check if new number already belongs to another vehicle
        if (!vehicle.getVehicleNumber().equals(vehicleDTO.getVehicleNumber())
                && vehicleRepository.existsByVehicleNumber(vehicleDTO.getVehicleNumber())) {
            throw new ResourceAlreadyExistsException(
                    "Vehicle number " + vehicleDTO.getVehicleNumber() + " already in use");
        }

        vehicle.setVehicleNumber(vehicleDTO.getVehicleNumber());
        vehicle.setOwnerName(vehicleDTO.getOwnerName());
        vehicle.setPhoneNumber(vehicleDTO.getPhoneNumber());
        vehicle.setVehicleType(vehicleDTO.getVehicleType());

        return mapToDTO(vehicleRepository.save(vehicle));
    }

    @Override
    public void deleteVehicle(Long id, String requesterUsername, boolean isAdmin) {
        Vehicle vehicle = vehicleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found with id: " + id));
        assertCanAccess(vehicle, requesterUsername, isAdmin);
        vehicleRepository.deleteById(id);
    }

    // --- Helpers ---

    private void assertCanAccess(Vehicle vehicle, String requesterUsername, boolean isAdmin) {
        if (isAdmin) return;
        boolean owns = vehicle.getOwner() != null && vehicle.getOwner().getUsername().equals(requesterUsername);
        if (!owns) {
            throw new AccessDeniedException("You can only manage your own vehicles");
        }
    }

    private Vehicle mapToEntity(VehicleDTO dto) {
        Vehicle v = new Vehicle();
        v.setVehicleNumber(dto.getVehicleNumber());
        v.setOwnerName(dto.getOwnerName());
        v.setPhoneNumber(dto.getPhoneNumber());
        v.setVehicleType(dto.getVehicleType());
        return v;
    }

    private VehicleDTO mapToDTO(Vehicle v) {
        VehicleDTO dto = new VehicleDTO();
        dto.setVehicleId(v.getVehicleId());
        dto.setVehicleNumber(v.getVehicleNumber());
        dto.setOwnerName(v.getOwnerName());
        dto.setPhoneNumber(v.getPhoneNumber());
        dto.setVehicleType(v.getVehicleType());
        dto.setOwnerUsername(v.getOwner() != null ? v.getOwner().getUsername() : null);
        return dto;
    }
}
