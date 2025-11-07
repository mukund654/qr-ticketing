package com.ticketing.qrapp.controller;

import com.google.zxing.WriterException;
import com.ticketing.qrapp.dto.UserRegistrationRequest;
import com.ticketing.qrapp.model.BeneficiaryCategory;
import com.ticketing.qrapp.model.User;
import com.ticketing.qrapp.service.QRCodeService;
import com.ticketing.qrapp.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {
    
    private final UserService userService;
    private final QRCodeService qrCodeService;
    
    /**
     * Register a new user
     */
    @PostMapping("/register")
    public ResponseEntity<User> registerUser(@Valid @RequestBody UserRegistrationRequest request) {
        User user = userService.registerUser(
            request.getName(),
            request.getEmail(),
            request.getPhoneNumber(),
            request.getGender(),
            request.getCategory(),
            request.getAddress(),
            request.getAge()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(user);
    }
    
    /**
     * Get user by QR code
     */
    @GetMapping("/qrcode/{qrCode}")
    public ResponseEntity<User> getUserByQRCode(@PathVariable String qrCode) {
        Optional<User> user = userService.getUserByQRCode(qrCode);
        return user.map(ResponseEntity::ok)
                   .orElse(ResponseEntity.notFound().build());
    }
    
    /**
     * Get user by ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<User> getUserById(@PathVariable Long id) {
        Optional<User> user = userService.getUserById(id);
        return user.map(ResponseEntity::ok)
                   .orElse(ResponseEntity.notFound().build());
    }
    
    /**
     * Get QR code image for a user
     */
    @GetMapping("/{id}/qrcode/image")
    public ResponseEntity<byte[]> getUserQRCodeImage(@PathVariable Long id) {
        try {
            Optional<User> user = userService.getUserById(id);
            if (!user.isPresent()) {
                return ResponseEntity.notFound().build();
            }
            
            byte[] qrImage = qrCodeService.generateQRCodeImage(user.get().getQrCode());
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.IMAGE_PNG);
            
            return ResponseEntity.ok()
                    .headers(headers)
                    .body(qrImage);
        } catch (WriterException | IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    /**
     * Get users by category
     */
    @GetMapping("/category/{category}")
    public ResponseEntity<List<User>> getUsersByCategory(@PathVariable BeneficiaryCategory category) {
        List<User> users = userService.getUsersByCategory(category);
        return ResponseEntity.ok(users);
    }
    
    /**
     * Get count of free service beneficiaries
     */
    @GetMapping("/beneficiaries/count")
    public ResponseEntity<Map<String, Long>> getBeneficiaryCount() {
        Long count = userService.getFreeServiceBeneficiaryCount();
        Map<String, Long> response = new HashMap<>();
        response.put("count", count);
        return ResponseEntity.ok(response);
    }
    
    /**
     * Deactivate user
     */
    @PutMapping("/{id}/deactivate")
    public ResponseEntity<User> deactivateUser(@PathVariable Long id) {
        User user = userService.deactivateUser(id);
        return ResponseEntity.ok(user);
    }
    
    /**
     * Update user
     */
    @PutMapping("/{id}")
    public ResponseEntity<User> updateUser(
            @PathVariable Long id,
            @RequestParam String name,
            @RequestParam(required = false) String address,
            @RequestParam(required = false) Integer age) {
        User user = userService.updateUser(id, name, address, age);
        return ResponseEntity.ok(user);
    }
}

