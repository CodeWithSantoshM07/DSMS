package com.dsms.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;

/**
 * Request payload for student registration. Bean Validation annotations
 * provide backend input validation (mirrors the HTML5/JS validation done in
 * the frontend).
 */
@Data
public class RegisterStudentRequest {

    @NotBlank(message = "Name is required")
    private String name;

    @NotBlank(message = "Email is required")
    @Email(message = "A valid email is required")
    private String email;

    @NotBlank(message = "Password is required")
    @Size(min = 6, message = "Password must be at least 6 characters")
    private String password;

    @NotBlank(message = "Department is required")
    private String department;

    @NotNull(message = "CGPA is required")
    @DecimalMin(value = "0.0", message = "CGPA cannot be negative")
    @DecimalMax(value = "10.0", message = "CGPA cannot exceed 10.0")
    private BigDecimal cgpa;

    @NotNull(message = "Annual income is required")
    @DecimalMin(value = "0.0", message = "Income cannot be negative")
    private BigDecimal income;
}
