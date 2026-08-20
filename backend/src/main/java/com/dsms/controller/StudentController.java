package com.dsms.controller;

import com.dsms.dto.LoginRequest;
import com.dsms.dto.RegisterStudentRequest;
import com.dsms.dto.StudentLoginResponse;
import com.dsms.dto.StudentProfileResponse;
import com.dsms.model.Student;
import com.dsms.service.StudentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST endpoints for student registration, login and profile under /api/students.
 */
@RestController
@RequestMapping("/api/students")
public class StudentController {

    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    @PostMapping("/register")
    public ResponseEntity<StudentLoginResponse> register(@Valid @RequestBody RegisterStudentRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(studentService.register(request));
    }

    @PostMapping("/login")
    public ResponseEntity<StudentLoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(studentService.login(request.getEmail(), request.getPassword()));
    }

    @GetMapping("/{studentId}/profile")
    public ResponseEntity<StudentProfileResponse> profile(@PathVariable Long studentId) {
        Student s = studentService.getById(studentId);
        return ResponseEntity.ok(StudentProfileResponse.from(s));
    }
}
