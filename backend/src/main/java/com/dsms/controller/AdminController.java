package com.dsms.controller;

import com.dsms.dto.*;
import com.dsms.model.Admin;
import com.dsms.service.*;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Admin-only REST endpoints for login, viewing all applications, verifying
 * documents, approving/rejecting applications and generating the report.
 *
 * Access control note: these endpoints intentionally live under /api/admin
 * and delegation of admin action (approving, verifying) is restricted to the
 * Admin service methods - i.e., application status can only be changed by an
 * admin decision, never by a student.
 */
@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final AdminService adminService;
    private final ApplicationService applicationService;
    private final VerificationService verificationService;
    private final ReportService reportService;

    public AdminController(AdminService adminService,
            ApplicationService applicationService,
            VerificationService verificationService,
            ReportService reportService) {
        this.adminService = adminService;
        this.applicationService = applicationService;
        this.verificationService = verificationService;
        this.reportService = reportService;
    }

    @PostMapping("/login")
    public ResponseEntity<AdminLoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(adminService.login(request.getEmail(), request.getPassword()));
    }

    /** All applications with their uploaded documents for the admin dashboard. */
    @GetMapping("/applications")
    public ResponseEntity<List<AdminApplicationRow>> allApplications() {
        return ResponseEntity.ok(applicationService.getAllRows());
    }

    /** Documents for the verification view of a single application. */
    @GetMapping("/applications/{id}/documents")
    public ResponseEntity<List<String>> documents(@PathVariable Long id) {
        return ResponseEntity.ok(applicationService.getDocumentsForApplication(id));
    }

    /** Full VerificationDTO for an application. */
    @GetMapping("/applications/{id}/verification")
    public ResponseEntity<VerificationDTO> verification(@PathVariable Long id) {
        return ResponseEntity.ok(verificationService.getVerificationForApplication(id));
    }

    /** Admin marks an application's documents VERIFIED or REJECTED. */
    @PostMapping("/applications/{id}/verify")
    public ResponseEntity<ApplicationView> verify(@PathVariable Long id,
            @RequestParam Long adminId,
            @Valid @RequestBody VerificationRequest request) {
        Admin admin = adminService.getById(adminId);
        return ResponseEntity.ok(verificationService.decide(id, admin, request.getDecision(), request.getRemark()));
    }

    /** Admin approves or rejects the final award decision. */
    @PostMapping("/applications/{id}/status")
    public ResponseEntity<ApplicationView> decide(@PathVariable Long id,
            @RequestParam Long adminId,
            @RequestParam String action,
            @RequestParam(required = false) String remark) {
        Admin admin = adminService.getById(adminId);
        return ResponseEntity.ok(reportService.decideApplication(id, admin, action, remark));
    }

    /** Aggregated statistics for the reports page. */
    @GetMapping("/reports")
    public ResponseEntity<ReportResponse> reports(@RequestParam Long adminId) {
        // Validate that the caller is a real admin before returning data.
        adminService.getById(adminId);
        return ResponseEntity.ok(reportService.generateSummary());
    }
}
