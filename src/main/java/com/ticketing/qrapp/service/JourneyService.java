package com.ticketing.qrapp.service;

import com.ticketing.qrapp.model.Journey;
import com.ticketing.qrapp.model.User;
import com.ticketing.qrapp.repository.JourneyRepository;
import com.ticketing.qrapp.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class JourneyService {
    
    private final JourneyRepository journeyRepository;
    private final UserRepository userRepository;
    
    /**
     * Record a journey when QR code is scanned
     */
    public Journey recordJourney(String qrCode, String busNumber, String routeNumber, 
                                 String fromStop, String toStop, Double fare, 
                                 String conductorId, String city) {
        
        Optional<User> userOpt = userRepository.findByQrCode(qrCode);
        if (!userOpt.isPresent()) {
            throw new RuntimeException("User not found with QR code: " + qrCode);
        }
        
        User user = userOpt.get();
        
        if (!user.getActive()) {
            throw new RuntimeException("User account is inactive");
        }
        
        Journey journey = new Journey();
        journey.setUser(user);
        journey.setBusNumber(busNumber);
        journey.setRouteNumber(routeNumber);
        journey.setFromStop(fromStop);
        journey.setToStop(toStop);
        journey.setConductorId(conductorId);
        journey.setCity(city);
        
        // Check if user is eligible for free service
        if (user.getFreeServiceEligible()) {
            journey.setIsFree(true);
            journey.setFare(0.0);
        } else {
            journey.setIsFree(false);
            journey.setFare(fare);
        }
        
        return journeyRepository.save(journey);
    }
    
    /**
     * Get all journeys for a user
     */
    public List<Journey> getUserJourneys(Long userId) {
        Optional<User> user = userRepository.findById(userId);
        if (!user.isPresent()) {
            throw new RuntimeException("User not found with id: " + userId);
        }
        return journeyRepository.findByUser(user.get());
    }
    
    /**
     * Get journeys by bus number
     */
    public List<Journey> getJourneysByBus(String busNumber) {
        return journeyRepository.findByBusNumber(busNumber);
    }
    
    /**
     * Get all free journeys
     */
    public List<Journey> getFreeJourneys() {
        return journeyRepository.findByIsFree(true);
    }
    
    /**
     * Get count of free journeys in a date range
     */
    public Long getFreeJourneysCount(LocalDateTime start, LocalDateTime end) {
        return journeyRepository.countFreeJourneysBetween(start, end);
    }
    
    /**
     * Get user journeys in a date range
     */
    public List<Journey> getUserJourneysBetween(Long userId, LocalDateTime start, LocalDateTime end) {
        return journeyRepository.findUserJourneysBetween(userId, start, end);
    }
    
    /**
     * Get journeys in a date range
     */
    public List<Journey> getJourneysBetween(LocalDateTime start, LocalDateTime end) {
        return journeyRepository.findByScanDateTimeBetween(start, end);
    }
}

