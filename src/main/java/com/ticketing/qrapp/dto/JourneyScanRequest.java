package com.ticketing.qrapp.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class JourneyScanRequest {
    
    @NotBlank(message = "QR code is required")
    private String qrCode;
    
    @NotBlank(message = "Bus number is required")
    private String busNumber;
    
    @NotBlank(message = "Route number is required")
    private String routeNumber;
    
    @NotBlank(message = "From stop is required")
    private String fromStop;
    
    @NotBlank(message = "To stop is required")
    private String toStop;
    
    @NotNull(message = "Fare is required")
    private Double fare;
    
    private String conductorId;
    
    private String city;
}

