package com.spms.serviceimpl;

import com.spms.dto.PaymentDTO;
import com.spms.entity.Payment;
import com.spms.entity.ParkingRecord;
import com.spms.exception.ResourceNotFoundException;
import com.spms.repository.ParkingRecordRepository;
import com.spms.repository.PaymentRepository;
import com.spms.service.PaymentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class PaymentServiceImpl implements PaymentService {

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private ParkingRecordRepository parkingRecordRepository;

    @Override
    public PaymentDTO processPayment(PaymentDTO paymentDTO) {
        ParkingRecord record = parkingRecordRepository.findById(paymentDTO.getRecordId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Parking record not found with id: " + paymentDTO.getRecordId()));

        Payment payment = new Payment();
        payment.setParkingRecord(record);
        payment.setAmount(paymentDTO.getAmount());
        payment.setPaymentMethod(paymentDTO.getPaymentMethod());
        payment.setPaymentDate(LocalDateTime.now());

        return mapToDTO(paymentRepository.save(payment));
    }

    @Override
    public List<PaymentDTO> getAllPayments() {
        return paymentRepository.findAll().stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<PaymentDTO> getPaymentsForOwner(String ownerUsername) {
        return paymentRepository.findAll().stream()
                .filter(p -> p.getParkingRecord().getVehicle().getOwner() != null
                        && ownerUsername.equals(p.getParkingRecord().getVehicle().getOwner().getUsername()))
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public PaymentDTO getPaymentById(Long id) {
        Payment payment = paymentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found with id: " + id));
        return mapToDTO(payment);
    }

    // --- Mapper ---

    private PaymentDTO mapToDTO(Payment p) {
        PaymentDTO dto = new PaymentDTO();
        dto.setPaymentId(p.getPaymentId());
        dto.setRecordId(p.getParkingRecord().getRecordId());
        dto.setAmount(p.getAmount());
        dto.setPaymentMethod(p.getPaymentMethod());
        dto.setPaymentDate(p.getPaymentDate());
        dto.setVehicleNumber(p.getParkingRecord().getVehicle().getVehicleNumber());
        dto.setOwnerName(p.getParkingRecord().getVehicle().getOwnerName());
        dto.setSlotNumber(p.getParkingRecord().getParkingSlot() != null
                ? p.getParkingRecord().getParkingSlot().getSlotNumber() : null);
        dto.setEntryTime(p.getParkingRecord().getEntryTime());
        dto.setExitTime(p.getParkingRecord().getExitTime());
        return dto;
    }
}
