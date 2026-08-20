package com.dsms.service;

import com.dsms.dto.RegisterStudentRequest;
import com.dsms.dto.StudentLoginResponse;
import com.dsms.exception.BadRequestException;
import com.dsms.exception.InvalidCredentialsException;
import com.dsms.exception.ResourceNotFoundException;
import com.dsms.model.Student;
import com.dsms.repository.StudentRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Business logic for student registration and login.
 *
 * OOP note: this is where the Student.register() domain behaviour is actually
 * orchestrated (the service layer, not the entity, is responsible for
 * persistence and security concerns).
 */
@Service
public class StudentService {

    private final StudentRepository studentRepository;
    private final PasswordEncoder passwordEncoder;

    public StudentService(StudentRepository studentRepository, PasswordEncoder passwordEncoder) {
        this.studentRepository = studentRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public StudentLoginResponse register(RegisterStudentRequest request) {
        if (studentRepository.existsByEmail(request.getEmail().trim().toLowerCase())) {
            throw new BadRequestException("An account with this email already exists");
        }

        Student student = new Student();
        student.setName(request.getName().trim());
        student.setEmail(request.getEmail().trim().toLowerCase());
        // Passwords are hashed (BCrypt) before storage - never stored in plain text.
        student.setPassword(passwordEncoder.encode(request.getPassword()));
        student.setDepartment(request.getDepartment().trim());
        student.setCgpa(request.getCgpa());
        student.setIncome(request.getIncome());

        Student saved = studentRepository.save(student);
        return StudentLoginResponse.from(saved);
    }

    public StudentLoginResponse login(String email, String rawPassword) {
        Student student = studentRepository.findByEmail(email.trim().toLowerCase())
                .orElseThrow(() -> new InvalidCredentialsException("Invalid email or password"));

        if (!passwordEncoder.matches(rawPassword, student.getPassword())) {
            throw new InvalidCredentialsException("Invalid email or password");
        }
        return StudentLoginResponse.from(student);
    }

    public Student getById(Long id) {
        return studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with id " + id));
    }
}
