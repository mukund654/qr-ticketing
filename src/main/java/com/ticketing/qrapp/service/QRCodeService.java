package com.ticketing.qrapp.service;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.UUID;

@Service
public class QRCodeService {
    
    private static final int QR_CODE_WIDTH = 300;
    private static final int QR_CODE_HEIGHT = 300;
    
    /**
     * Generates a unique QR code identifier (like UPI ID)
     */
    public String generateUniqueQRIdentifier(String phoneNumber) {
        // Format: TICKET-<last4digits>-<UUID>
        String last4Digits = phoneNumber.length() >= 4 
            ? phoneNumber.substring(phoneNumber.length() - 4) 
            : phoneNumber;
        String uniqueId = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        return String.format("TICKET-%s-%s", last4Digits, uniqueId);
    }
    
    /**
     * Generates QR code image as byte array
     */
    public byte[] generateQRCodeImage(String qrCodeText) throws WriterException, IOException {
        QRCodeWriter qrCodeWriter = new QRCodeWriter();
        BitMatrix bitMatrix = qrCodeWriter.encode(qrCodeText, BarcodeFormat.QR_CODE, 
                                                    QR_CODE_WIDTH, QR_CODE_HEIGHT);
        
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        MatrixToImageWriter.writeToStream(bitMatrix, "PNG", outputStream);
        return outputStream.toByteArray();
    }
    
    /**
     * Creates journey-specific QR data with user and journey details
     */
    public String createJourneyQRData(String userQRCode, String busNumber, String routeNumber) {
        // Format: userQRCode|busNumber|routeNumber|timestamp
        return String.format("%s|%s|%s|%d", 
            userQRCode, busNumber, routeNumber, System.currentTimeMillis());
    }
}

