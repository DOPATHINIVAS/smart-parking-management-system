package com.spms.repository;

import com.spms.entity.ParkingRate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ParkingRateRepository extends JpaRepository<ParkingRate, Long> {
    Optional<ParkingRate> findByVehicleCategoryIgnoreCase(String vehicleCategory);
    boolean existsByVehicleCategoryIgnoreCase(String vehicleCategory);
}
