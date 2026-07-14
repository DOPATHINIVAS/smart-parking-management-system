package com.spms.repository;

import com.spms.entity.ParkingRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface ParkingRecordRepository extends JpaRepository<ParkingRecord, Long> {

    Optional<ParkingRecord> findByVehicle_VehicleNumberAndIsActiveTrue(String vehicleNumber);

    List<ParkingRecord> findByVehicle_VehicleId(Long vehicleId);

    List<ParkingRecord> findByIsActiveTrue();

    @Query("SELECT pr FROM ParkingRecord pr WHERE pr.exitTime BETWEEN :startDate AND :endDate")
    List<ParkingRecord> findByExitTimeBetween(
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);

    @Query("SELECT SUM(pr.parkingFee) FROM ParkingRecord pr WHERE pr.exitTime BETWEEN :startDate AND :endDate")
    Double sumRevenueByDateRange(
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);

    long countByEntryTimeBetween(LocalDateTime start, LocalDateTime end);

    long countByExitTimeBetween(LocalDateTime start, LocalDateTime end);
}
