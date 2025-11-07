package com.ticketing.qrapp.repository;

import com.ticketing.qrapp.model.Journey;
import com.ticketing.qrapp.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface JourneyRepository extends JpaRepository<Journey, Long> {
    
    List<Journey> findByUser(User user);
    
    List<Journey> findByBusNumber(String busNumber);
    
    List<Journey> findByIsFree(Boolean isFree);
    
    List<Journey> findByScanDateTimeBetween(LocalDateTime start, LocalDateTime end);
    
    @Query("SELECT COUNT(j) FROM Journey j WHERE j.isFree = true AND j.scanDateTime BETWEEN :start AND :end")
    Long countFreeJourneysBetween(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);
    
    @Query("SELECT j FROM Journey j WHERE j.user.id = :userId AND j.scanDateTime BETWEEN :start AND :end")
    List<Journey> findUserJourneysBetween(@Param("userId") Long userId, 
                                          @Param("start") LocalDateTime start, 
                                          @Param("end") LocalDateTime end);
    
    @Query("SELECT COUNT(j) FROM Journey j WHERE j.user.category = :category AND j.scanDateTime BETWEEN :start AND :end")
    Long countByCategoryBetween(@Param("category") String category, 
                                @Param("start") LocalDateTime start, 
                                @Param("end") LocalDateTime end);
}

