package com.spms.service;

import com.spms.dto.CheckInDTO;
import com.spms.dto.CheckOutDTO;
import com.spms.dto.ParkingRecordDTO;

import java.util.List;

public interface ParkingService {

    ParkingRecordDTO checkIn(CheckInDTO checkInDTO);

    ParkingRecordDTO checkOut(CheckOutDTO checkOutDTO);

    List<ParkingRecordDTO> getParkingHistory();

    List<ParkingRecordDTO> getParkingHistoryByVehicle(Long vehicleId);
}
