package com.ticketing.qrapp.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "journeys")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Journey {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    
    @Column(nullable = false)
    private String busNumber;
    
    @Column(nullable = false)
    private String routeNumber;
    
    @Column(nullable = false)
    private String fromStop;
    
    @Column(nullable = false)
    private String toStop;
    
    @Column(nullable = false)
    private LocalDateTime scanDateTime;
    
    @Column(nullable = false)
    private Double fare;
    
    @Column(nullable = false)
    private Boolean isFree = false;
    
    private String conductorId; // ID of the conductor who scanned
    
    private String city;
    
    @PrePersist
    protected void onCreate() {
        scanDateTime = LocalDateTime.now();
    }
}

