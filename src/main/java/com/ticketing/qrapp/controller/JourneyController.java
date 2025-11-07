package com.ticketing.qrapp.controller;

import com.ticketing.qrapp.dto.JourneyScanRequest;
import com.ticketing.qrapp.model.Journey;
import com.ticketing.qrapp.service.JourneyService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/journeys")
@RequiredArgsConstructor
public class JourneyController {
    
    private final JourneyService journeyService;
    
    /**
     * Scan QR code and record journey
     */
    @PostMapping("/scan")
    public ResponseEntity<Journey> scanAndRecordJourney(@Valid @RequestBody JourneyScanRequest request) {
        Journey journey = journeyService.recordJourney(
            request.getQrCode(),
            request.getBusNumber(),
            request.getRouteNumber(),
            request.getFromStop(),
            request.getToStop(),
            request.getFare(),
            request.getConductorId(),
            request.getCity()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(journey);
    }
    
    /**
     * Get all journeys for a user
     */
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Journey>> getUserJourneys(@PathVariable Long userId) {
        List<Journey> journeys = journeyService.getUserJourneys(userId);
        return ResponseEntity.ok(journeys);
    }
    
    /**
     * Get journeys by bus number
     */
    @GetMapping("/bus/{busNumber}")
    public ResponseEntity<List<Journey>> getJourneysByBus(@PathVariable String busNumber) {
        List<Journey> journeys = journeyService.getJourneysByBus(busNumber);
        return ResponseEntity.ok(journeys);
    }
    
    /**
     * Get all free journeys
     */
    @GetMapping("/free")
    public ResponseEntity<List<Journey>> getFreeJourneys() {
        List<Journey> journeys = journeyService.getFreeJourneys();
        return ResponseEntity.ok(journeys);
    }
    
    /**
     * Get user journeys in date range
     */
    @GetMapping("/user/{userId}/date-range")
    public ResponseEntity<List<Journey>> getUserJourneysBetween(
            @PathVariable Long userId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime end) {
        List<Journey> journeys = journeyService.getUserJourneysBetween(userId, start, end);
        return ResponseEntity.ok(journeys);
    }
    
    /**
     * Get journeys in date range
     */
    @GetMapping("/date-range")
    public ResponseEntity<List<Journey>> getJourneysBetween(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime end) {
        List<Journey> journeys = journeyService.getJourneysBetween(start, end);
        return ResponseEntity.ok(journeys);
    }
    
    /**
     * Get analytics: count of free journeys in date range
     */
    @GetMapping("/analytics/free-count")
    public ResponseEntity<Map<String, Long>> getFreeJourneysCount(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime end) {
        Long count = journeyService.getFreeJourneysCount(start, end);
        Map<String, Long> response = new HashMap<>();
        response.put("freeJourneysCount", count);
        return ResponseEntity.ok(response);
    }
}

