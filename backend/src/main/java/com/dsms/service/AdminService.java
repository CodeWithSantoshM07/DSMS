package com.dsms.service;

import com.dsms.dto.AdminLoginResponse;
import com.dsms.exception.InvalidCredentialsException;
import com.dsms.exception.ResourceNotFoundException;
import com.dsms.model.Admin;
import com.dsms.repository.AdminRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/**
 * Admin authentication and access to the admin account.
 */
@Service
public class AdminService {

    private final AdminRepository adminRepository;
    private final PasswordEncoder passwordEncoder;

    public AdminService(AdminRepository adminRepository, PasswordEncoder passwordEncoder) {
        this.adminRepository = adminRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public AdminLoginResponse login(String email, String rawPassword) {
        Admin admin = adminRepository.findByEmail(email.trim().toLowerCase())
                .orElseThrow(() -> new InvalidCredentialsException("Invalid email or password"));

        if (!passwordEncoder.matches(rawPassword, admin.getPassword())) {
            throw new InvalidCredentialsException("Invalid email or password");
        }
        return AdminLoginResponse.from(admin);
    }

    public Admin getById(Long id) {
        return adminRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Admin not found with id " + id));
    }
}
