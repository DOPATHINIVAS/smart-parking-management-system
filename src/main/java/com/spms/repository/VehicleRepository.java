package com.spms.repository;

import com.spms.entity.Vehicle;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface VehicleRepository extends JpaRepository<Vehicle, Long> {

    Optional<Vehicle> findByVehicleNumber(String vehicleNumber);

    List<Vehicle> findByOwnerNameContainingIgnoreCase(String ownerName);

    boolean existsByVehicleNumber(String vehicleNumber);

    List<Vehicle> findByVehicleNumberContainingIgnoreCaseOrOwnerNameContainingIgnoreCaseOrPhoneNumberContainingIgnoreCase(
            String vehicleNumber, String ownerName, String phoneNumber);

    List<Vehicle> findByVehicleTypeIgnoreCase(String vehicleType);

    List<Vehicle> findByOwner_Username(String username);
}
