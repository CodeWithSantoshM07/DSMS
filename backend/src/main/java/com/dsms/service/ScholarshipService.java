package com.dsms.service;

import com.dsms.dto.ScholarshipView;
import com.dsms.model.Scholarship;
import com.dsms.model.Student;
import com.dsms.repository.ScholarshipRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Business logic for listing scholarships. The automatic eligibility check
 * and polymorphic amount calculation for each scholarship happen here when
 * preparing the dashboard for a student.
 */
@Service
public class ScholarshipService {

    private final ScholarshipRepository scholarshipRepository;

    public ScholarshipService(ScholarshipRepository scholarshipRepository) {
        this.scholarshipRepository = scholarshipRepository;
    }

    public List<ScholarshipView> listForStudent(Student student) {
        return scholarshipRepository.findAll().stream()
                .map(s -> ScholarshipView.from(s, student))
                .collect(Collectors.toList());
    }
}
