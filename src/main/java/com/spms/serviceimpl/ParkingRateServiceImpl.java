package com.spms.serviceimpl;

import com.spms.dto.ParkingRateDTO;
import com.spms.entity.ParkingRate;
import com.spms.exception.ResourceAlreadyExistsException;
import com.spms.exception.ResourceNotFoundException;
import com.spms.repository.ParkingRateRepository;
import com.spms.service.ParkingRateService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ParkingRateServiceImpl implements ParkingRateService {

    @Autowired
    private ParkingRateRepository parkingRateRepository;

    @Override
    public ParkingRateDTO createRate(ParkingRateDTO dto) {
        if (parkingRateRepository.existsByVehicleCategoryIgnoreCase(dto.getVehicleCategory())) {
            throw new ResourceAlreadyExistsException(
                    "A rate for category '" + dto.getVehicleCategory() + "' already exists — use update instead");
        }
        return mapToDTO(parkingRateRepository.save(mapToEntity(new ParkingRate(), dto)));
    }

    @Override
    public ParkingRateDTO updateRate(Long id, ParkingRateDTO dto) {
        ParkingRate rate = parkingRateRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Rate not found with id: " + id));
        return mapToDTO(parkingRateRepository.save(mapToEntity(rate, dto)));
    }

    @Override
    public void deleteRate(Long id) {
        if (!parkingRateRepository.existsById(id)) {
            throw new ResourceNotFoundException("Rate not found with id: " + id);
        }
        parkingRateRepository.deleteById(id);
    }

    @Override
    public List<ParkingRateDTO> getAllRates() {
        return parkingRateRepository.findAll().stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public ParkingRateDTO getRateForCategory(String category) {
        return parkingRateRepository.findByVehicleCategoryIgnoreCase(category)
                .map(this::mapToDTO)
                .orElse(null); // caller falls back to a default rate
    }

    private ParkingRate mapToEntity(ParkingRate rate, ParkingRateDTO dto) {
        rate.setVehicleCategory(dto.getVehicleCategory());
        rate.setHourlyRate(dto.getHourlyRate());
        if (dto.getDailyRate() != null) rate.setDailyRate(dto.getDailyRate());
        if (dto.getWeeklyRate() != null) rate.setWeeklyRate(dto.getWeeklyRate());
        if (dto.getMonthlyRate() != null) rate.setMonthlyRate(dto.getMonthlyRate());
        rate.setNightRate(dto.getNightRate());
        if (dto.getWeekendMultiplier() != null) rate.setWeekendMultiplier(dto.getWeekendMultiplier());
        if (dto.getMinimumFee() != null) rate.setMinimumFee(dto.getMinimumFee());
        return rate;
    }

    private ParkingRateDTO mapToDTO(ParkingRate rate) {
        return new ParkingRateDTO(
                rate.getRateId(), rate.getVehicleCategory(), rate.getHourlyRate(),
                rate.getDailyRate(), rate.getWeeklyRate(), rate.getMonthlyRate(),
                rate.getNightRate(), rate.getWeekendMultiplier(), rate.getMinimumFee());
    }
}
