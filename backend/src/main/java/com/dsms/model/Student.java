package com.dsms.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Student entity - represents a registered student who can browse
 * scholarships, submit applications and track their status.
 *
 * OOP note (Encapsulation): fields are private with controlled access via
 * getters/setters. The relationship to Application models the
 * "Student applies for Scholarship" one-to-many association from the UML
 * diagram (one student -> many applications).
 */
@Entity
@Table(name = "students")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Student {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "student_id")
    private Long studentId;

    @NotBlank
    @Column(nullable = false)
    private String name;

    @NotBlank
    @Email
    @Column(nullable = false, unique = true)
    private String email;

    @NotBlank
    @JsonIgnore
    @Column(nullable = false)
    private String password;

    @NotBlank
    @Column(nullable = false)
    private String department;

    @NotNull
    @DecimalMin("0.0")
    @DecimalMax("10.0")
    @Column(nullable = false, precision = 4, scale = 2)
    private BigDecimal cgpa;

    @NotNull
    @DecimalMin("0.0")
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal income;

    @OneToMany(mappedBy = "student", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore
    private List<Application> applications = new ArrayList<>();

    /** register() - conceptual OOAD behaviour, actual persistence in StudentService. */
    public void register() {
        // Delegated to StudentService.register()
    }

    /** applyScholarship() - conceptual OOAD behaviour, orchestration in ApplicationService. */
    public void applyScholarship() {
        // Delegated to ApplicationService.apply()
    }

    /** viewStatus() - conceptual OOAD behaviour, query in ApplicationService. */
    public void viewStatus() {
        // Delegated to ApplicationService.getForStudent()
    }
}
