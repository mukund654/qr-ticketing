package com.ticketing.qrapp.dto;

import com.ticketing.qrapp.model.BeneficiaryCategory;
import com.ticketing.qrapp.model.Gender;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class UserRegistrationRequest {
    
    @NotBlank(message = "Name is required")
    private String name;
    
    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    private String email;
    
    @NotBlank(message = "Phone number is required")
    private String phoneNumber;
    
    @NotNull(message = "Gender is required")
    private Gender gender;
    
    @NotNull(message = "Category is required")
    private BeneficiaryCategory category;
    
    private String address;
    
    private Integer age;
}

