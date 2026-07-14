package com.spms.service;

import com.spms.dto.ParkingSlotDTO;

import java.util.List;

public interface ParkingSlotService {

    ParkingSlotDTO createSlot(ParkingSlotDTO slotDTO);

    ParkingSlotDTO getSlotById(Long id);

    List<ParkingSlotDTO> getAllSlots();

    List<ParkingSlotDTO> getAvailableSlots();

    ParkingSlotDTO updateSlot(Long id, ParkingSlotDTO slotDTO);

    void deleteSlot(Long id);
}
