package com.spms.serviceimpl;

import com.spms.dto.ParkingSlotDTO;
import com.spms.entity.ParkingSlot;
import com.spms.exception.ResourceAlreadyExistsException;
import com.spms.exception.ResourceNotFoundException;
import com.spms.repository.ParkingSlotRepository;
import com.spms.service.ParkingSlotService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ParkingSlotServiceImpl implements ParkingSlotService {

    @Autowired
    private ParkingSlotRepository parkingSlotRepository;

    @Override
    public ParkingSlotDTO createSlot(ParkingSlotDTO slotDTO) {
        if (parkingSlotRepository.existsBySlotNumber(slotDTO.getSlotNumber())) {
            throw new ResourceAlreadyExistsException(
                    "Slot with number " + slotDTO.getSlotNumber() + " already exists");
        }
        ParkingSlot slot = mapToEntity(slotDTO);
        slot.setStatus("AVAILABLE");
        return mapToDTO(parkingSlotRepository.save(slot));
    }

    @Override
    public ParkingSlotDTO getSlotById(Long id) {
        ParkingSlot slot = parkingSlotRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Parking slot not found with id: " + id));
        return mapToDTO(slot);
    }

    @Override
    public List<ParkingSlotDTO> getAllSlots() {
        return parkingSlotRepository.findAll().stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<ParkingSlotDTO> getAvailableSlots() {
        return parkingSlotRepository.findByStatus("AVAILABLE").stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public ParkingSlotDTO updateSlot(Long id, ParkingSlotDTO slotDTO) {
        ParkingSlot slot = parkingSlotRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Parking slot not found with id: " + id));

        slot.setSlotNumber(slotDTO.getSlotNumber());
        slot.setSlotType(slotDTO.getSlotType());
        if (slotDTO.getStatus() != null) {
            slot.setStatus(slotDTO.getStatus());
        }
        if (slotDTO.getFloorNumber() != null) {
            slot.setFloorNumber(slotDTO.getFloorNumber());
        }
        if (slotDTO.getCategory() != null) {
            slot.setCategory(slotDTO.getCategory());
        }
        return mapToDTO(parkingSlotRepository.save(slot));
    }

    @Override
    public void deleteSlot(Long id) {
        ParkingSlot slot = parkingSlotRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Parking slot not found with id: " + id));
        if ("OCCUPIED".equals(slot.getStatus())) {
            throw new IllegalStateException("Cannot delete an occupied parking slot");
        }
        parkingSlotRepository.deleteById(id);
    }

    // --- Mappers ---

    private ParkingSlot mapToEntity(ParkingSlotDTO dto) {
        ParkingSlot s = new ParkingSlot();
        s.setSlotNumber(dto.getSlotNumber());
        s.setSlotType(dto.getSlotType());
        s.setStatus(dto.getStatus() != null ? dto.getStatus() : "AVAILABLE");
        s.setFloorNumber(dto.getFloorNumber() != null ? dto.getFloorNumber() : 1);
        s.setCategory(dto.getCategory() != null ? dto.getCategory() : "CAR");
        return s;
    }

    public ParkingSlotDTO mapToDTO(ParkingSlot s) {
        ParkingSlotDTO dto = new ParkingSlotDTO();
        dto.setSlotId(s.getSlotId());
        dto.setSlotNumber(s.getSlotNumber());
        dto.setSlotType(s.getSlotType());
        dto.setStatus(s.getStatus());
        dto.setFloorNumber(s.getFloorNumber());
        dto.setCategory(s.getCategory());
        return dto;
    }
}
