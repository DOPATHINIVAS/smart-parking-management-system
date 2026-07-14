package com.spms.repository;

import com.spms.entity.ParkingSlot;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ParkingSlotRepository extends JpaRepository<ParkingSlot, Long> {

    List<ParkingSlot> findByStatus(String status);

    Optional<ParkingSlot> findFirstByStatus(String status);

    boolean existsBySlotNumber(String slotNumber);

    long countByStatus(String status);
}
