package com.dsms.dto;

import com.dsms.model.Student;
import lombok.*;

/**
 * Response object returned after a successful student login. Deliberately
 * excludes the password (never send credentials back to the client).
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class StudentLoginResponse {

    private Long studentId;
    private String name;
    private String email;
    private String department;
    private String message;

    public static StudentLoginResponse from(Student s) {
        StudentLoginResponse r = new StudentLoginResponse();
        r.setStudentId(s.getStudentId());
        r.setName(s.getName());
        r.setEmail(s.getEmail());
        r.setDepartment(s.getDepartment());
        r.setMessage("Login successful");
        return r;
    }
}
