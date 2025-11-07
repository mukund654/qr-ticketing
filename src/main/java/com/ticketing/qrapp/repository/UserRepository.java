package com.ticketing.qrapp.repository;

import com.ticketing.qrapp.model.BeneficiaryCategory;
import com.ticketing.qrapp.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    
    Optional<User> findByQrCode(String qrCode);
    
    Optional<User> findByEmail(String email);
    
    Optional<User> findByPhoneNumber(String phoneNumber);
    
    List<User> findByCategory(BeneficiaryCategory category);
    
    List<User> findByFreeServiceEligible(Boolean eligible);
    
    Long countByFreeServiceEligible(Boolean eligible);
}

