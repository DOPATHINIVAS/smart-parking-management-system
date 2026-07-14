package com.spms.serviceimpl;

import com.spms.entity.ParkingRecord;
import com.spms.entity.Payment;
import com.spms.exception.ResourceNotFoundException;
import com.spms.repository.ParkingRecordRepository;
import com.spms.repository.PaymentRepository;
import com.spms.service.ReceiptService;
import com.spms.util.QrCodeUtil;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.Duration;
import java.time.format.DateTimeFormatter;

@Service
public class ReceiptServiceImpl implements ReceiptService {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd-MMM-yyyy HH:mm");
    private static final PDType1Font FONT_BOLD = new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD);
    private static final PDType1Font FONT_REGULAR = new PDType1Font(Standard14Fonts.FontName.HELVETICA);

    @Autowired
    private ParkingRecordRepository parkingRecordRepository;

    @Autowired
    private PaymentRepository paymentRepository;

    @Override
    public byte[] generateReceiptPdf(Long recordId) {
        ParkingRecord record = parkingRecordRepository.findById(recordId)
                .orElseThrow(() -> new ResourceNotFoundException("Parking record not found with id: " + recordId));
        if (record.getExitTime() == null) {
            throw new IllegalStateException("Receipt is only available after checkout");
        }
        Payment payment = paymentRepository.findByParkingRecord_RecordId(recordId).orElse(null);

        try (PDDocument doc = new PDDocument()) {
            PDPage page = new PDPage(PDRectangle.A5);
            doc.addPage(page);

            String receiptNumber = "SPMS-RCPT-" + String.format("%06d", record.getRecordId());
            String qrPayload = receiptNumber + "|" + record.getVehicle().getVehicleNumber()
                    + "|" + record.getExitTime();
            byte[] qrPng = QrCodeUtil.generatePng(qrPayload, 220);
            PDImageXObject qrImage = PDImageXObject.createFromByteArray(doc, qrPng, "qr");

            long minutes = Duration.between(record.getEntryTime(), record.getExitTime()).toMinutes();
            String duration = (minutes / 60) + "h " + (minutes % 60) + "m";
            double fee = record.getParkingFee() != null ? record.getParkingFee() : 0.0;

            try (PDPageContentStream cs = new PDPageContentStream(doc, page)) {
                float x = 40, y = 780, leading = 20;

                cs.beginText();
                cs.setFont(FONT_BOLD, 18);
                cs.newLineAtOffset(x, y);
                cs.showText("Smart Parking Management System");
                cs.endText();
                y -= leading + 4;

                cs.beginText();
                cs.setFont(FONT_REGULAR, 10);
                cs.newLineAtOffset(x, y);
                cs.showText("Official Parking Receipt");
                cs.endText();
                y -= leading * 1.5f;

                y = writeLine(cs, x, y, leading, "Receipt No:", receiptNumber);
                y = writeLine(cs, x, y, leading, "Vehicle Number:", record.getVehicle().getVehicleNumber());
                y = writeLine(cs, x, y, leading, "Vehicle Type:", nullSafe(record.getVehicle().getVehicleType()));
                y = writeLine(cs, x, y, leading, "Owner Name:", nullSafe(record.getVehicle().getOwnerName()));
                y = writeLine(cs, x, y, leading, "Slot Number:", record.getParkingSlot().getSlotNumber());
                y = writeLine(cs, x, y, leading, "Entry Time:", record.getEntryTime().format(FMT));
                y = writeLine(cs, x, y, leading, "Exit Time:", record.getExitTime().format(FMT));
                y = writeLine(cs, x, y, leading, "Duration:", duration);
                y -= 6;
                y = writeLine(cs, x, y, leading, "Parking Fee:", String.format("Rs. %.2f", fee));
                y = writeLine(cs, x, y, leading, "Total Amount:", String.format("Rs. %.2f", fee));
                if (payment != null) {
                    y = writeLine(cs, x, y, leading, "Payment Method:", nullSafe(payment.getPaymentMethod()));
                    y = writeLine(cs, x, y, leading, "Payment Date:", payment.getPaymentDate().format(FMT));
                }

                cs.drawImage(qrImage, x, y - 130, 110, 110);

                cs.beginText();
                cs.setFont(FONT_REGULAR, 8);
                cs.newLineAtOffset(x, y - 145);
                cs.showText("Scan to verify this receipt");
                cs.endText();
            }

            ByteArrayOutputStream out = new ByteArrayOutputStream();
            doc.save(out);
            return out.toByteArray();
        } catch (IOException e) {
            throw new RuntimeException("Failed to generate receipt PDF", e);
        } catch (com.google.zxing.WriterException e) {
            throw new RuntimeException("Failed to generate receipt QR code", e);
        }
    }

    private float writeLine(PDPageContentStream cs, float x, float y, float leading,
                             String label, String value) throws IOException {
        cs.beginText();
        cs.setFont(FONT_BOLD, 10);
        cs.newLineAtOffset(x, y);
        cs.showText(label);
        cs.endText();

        cs.beginText();
        cs.setFont(FONT_REGULAR, 10);
        cs.newLineAtOffset(x + 130, y);
        cs.showText(value != null ? value : "-");
        cs.endText();

        return y - leading;
    }

    private String nullSafe(String s) {
        return s == null ? "-" : s;
    }
}
