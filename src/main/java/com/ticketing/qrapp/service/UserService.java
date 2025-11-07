package com.ticketing.qrapp.service;

import com.ticketing.qrapp.model.BeneficiaryCategory;
import com.ticketing.qrapp.model.Gender;
import com.ticketing.qrapp.model.User;
import com.ticketing.qrapp.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UserService {
    
    private final UserRepository userRepository;
    private final QRCodeService qrCodeService;
    
    /**
     * Register a new user and generate unique QR code
     */
    public User registerUser(String name, String email, String phoneNumber, 
                            Gender gender, BeneficiaryCategory category, String address, Integer age) {
        
        // Check if user already exists
        if (userRepository.findByEmail(email).isPresent()) {
            throw new RuntimeException("User with email " + email + " already exists");
        }
        
        if (userRepository.findByPhoneNumber(phoneNumber).isPresent()) {
            throw new RuntimeException("User with phone number " + phoneNumber + " already exists");
        }
        
        User user = new User();
        user.setName(name);
        user.setEmail(email);
        user.setPhoneNumber(phoneNumber);
        user.setGender(gender);
        user.setCategory(category);
        user.setAddress(address);
        user.setAge(age);
        
        // Generate unique QR code
        String qrCode = qrCodeService.generateUniqueQRIdentifier(phoneNumber);
        user.setQrCode(qrCode);
        
        // Mark women as eligible for free service if category is FREE_WOMEN_PASS
        if (category == BeneficiaryCategory.FREE_WOMEN_PASS && gender == Gender.FEMALE) {
            user.setFreeServiceEligible(true);
        }
        
        return userRepository.save(user);
    }
    
    /**
     * Get user by QR code
     */
    public Optional<User> getUserByQRCode(String qrCode) {
        return userRepository.findByQrCode(qrCode);
    }
    
    /**
     * Get user by ID
     */
    public Optional<User> getUserById(Long id) {
        return userRepository.findById(id);
    }
    
    /**
     * Get all users in a category
     */
    public List<User> getUsersByCategory(BeneficiaryCategory category) {
        return userRepository.findByCategory(category);
    }
    
    /**
     * Get count of free service beneficiaries
     */
    public Long getFreeServiceBeneficiaryCount() {
        return userRepository.countByFreeServiceEligible(true);
    }
    
    /**
     * Deactivate user account
     */
    public User deactivateUser(Long userId) {
        Optional<User> user = userRepository.findById(userId);
        if (user.isPresent()) {
            User u = user.get();
            u.setActive(false);
            return userRepository.save(u);
        }
        throw new RuntimeException("User not found with id: " + userId);
    }
    
    /**
     * Update user information
     */
    public User updateUser(Long userId, String name, String address, Integer age) {
        Optional<User> user = userRepository.findById(userId);
        if (user.isPresent()) {
            User u = user.get();
            u.setName(name);
            u.setAddress(address);
            u.setAge(age);
            return userRepository.save(u);
        }
        throw new RuntimeException("User not found with id: " + userId);
    }
}

