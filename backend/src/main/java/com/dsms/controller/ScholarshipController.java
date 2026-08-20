package com.dsms.controller;

import com.dsms.dto.ScholarshipView;
import com.dsms.model.Student;
import com.dsms.service.ScholarshipService;
import com.dsms.service.StudentService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST endpoints for listing scholarships under /api/scholarships.
 */
@RestController
@RequestMapping("/api/scholarships")
public class ScholarshipController {

    private final ScholarshipService scholarshipService;
    private final StudentService studentService;

    public ScholarshipController(ScholarshipService scholarshipService, StudentService studentService) {
        this.scholarshipService = scholarshipService;
        this.studentService = studentService;
    }

    /** Lists scholarships; optionally computes eligibility for a given student. */
    @GetMapping
    public ResponseEntity<List<ScholarshipView>> list(@RequestParam(required = false) Long studentId) {
        if (studentId != null) {
            Student student = studentService.getById(studentId);
            return ResponseEntity.ok(scholarshipService.listForStudent(student));
        }
        return ResponseEntity.ok(scholarshipService.listForStudent(null));
    }
}
