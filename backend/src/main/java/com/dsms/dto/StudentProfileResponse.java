package com.dsms.dto;

import com.dsms.model.Student;
import lombok.*;

import java.math.BigDecimal;

/**
 * Student profile used by the dashboard. Excludes the password.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class StudentProfileResponse {

    private Long studentId;
    private String name;
    private String email;
    private String department;
    private BigDecimal cgpa;
    private BigDecimal income;

    public static StudentProfileResponse from(Student s) {
        StudentProfileResponse r = new StudentProfileResponse();
        r.setStudentId(s.getStudentId());
        r.setName(s.getName());
        r.setEmail(s.getEmail());
        r.setDepartment(s.getDepartment());
        r.setCgpa(s.getCgpa());
        r.setIncome(s.getIncome());
        return r;
    }
}
