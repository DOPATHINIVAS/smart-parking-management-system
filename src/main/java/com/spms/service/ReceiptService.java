package com.spms.service;

public interface ReceiptService {
    // Renders a full parking receipt (fee breakdown + embedded QR) as PDF bytes.
    byte[] generateReceiptPdf(Long recordId);
}
