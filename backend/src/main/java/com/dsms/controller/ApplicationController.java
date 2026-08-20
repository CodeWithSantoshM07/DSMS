package com.dsms.controller;

import com.dsms.dto.ApplicationView;
import com.dsms.service.ApplicationService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * REST endpoints for student-facing application operations: submit a new
 * application, list a student's own applications, and view status of a single
 * application. Students can only ever access their own applications (the
 * ownership check lives in the service layer).
 */
@RestController
@RequestMapping("/api/applications")
public class ApplicationController {

    private final ApplicationService applicationService;

    public ApplicationController(ApplicationService applicationService) {
        this.applicationService = applicationService;
    }

    /** Submit a new application with optional document uploads (multipart). */
    @PostMapping
    public ResponseEntity<ApplicationView> apply(@RequestParam Long studentId,
                                                 @RequestParam Long scholarshipId,
                                                 @RequestParam(required = false) String studentName,
                                                 @RequestParam(value = "files", required = false) List<MultipartFile> files) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(applicationService.apply(studentId, scholarshipId, studentName, files));
    }

    /** List applications belonging to one student. */
    @GetMapping
    public ResponseEntity<List<ApplicationView>> listForStudent(@RequestParam Long studentId) {
        return ResponseEntity.ok(applicationService.getForStudent(studentId));
    }

    /** View status/eligibility of a single application (owner-scoped). */
    @GetMapping("/{applicationId}")
    public ResponseEntity<ApplicationView> viewApplication(@PathVariable Long applicationId,
                                                           @RequestParam Long studentId) {
        return ResponseEntity.ok(applicationService.getViewForStudent(applicationId, studentId));
    }
}
