package com.dsms.dto;

import com.dsms.model.Application;
import com.dsms.model.ApplicationStatus;
import com.dsms.model.VerificationStatus;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * View of one scholarship application including student/eligibility context
 * and the linked verification state. Used on both student and admin dashboards.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ApplicationView {

    private Long applicationId;
    private Long studentId;
    private String studentName;
    private String department;
    private BigDecimal cgpa;
    private BigDecimal income;
    private Long scholarshipId;
    private String scholarshipName;
    private String scholarshipType;
    private boolean eligible;
    private BigDecimal calculatedAmount;
    private ApplicationStatus status;
    private VerificationStatus verificationStatus;
    private String remark;
    private LocalDateTime appliedAt;
    private LocalDateTime decidedAt;

    public static ApplicationView from(Application app) {
        ApplicationView v = new ApplicationView();
        v.setApplicationId(app.getApplicationId());
        if (app.getStudent() != null) {
            v.setStudentId(app.getStudent().getStudentId());
            v.setStudentName(app.getStudent().getName());
            v.setDepartment(app.getStudent().getDepartment());
            v.setCgpa(app.getStudent().getCgpa());
            v.setIncome(app.getStudent().getIncome());
        }
        if (app.getScholarship() != null) {
            v.setScholarshipId(app.getScholarship().getScholarshipId());
            v.setScholarshipName(app.getScholarship().getName());
            v.setScholarshipType(app.getScholarship().getType());
        }
        v.setEligible(app.isEligible());
        v.setCalculatedAmount(app.getCalculatedAmount());
        v.setStatus(app.getStatus());
        if (app.getVerification() != null) {
            v.setVerificationStatus(app.getVerification().getStatus());
            v.setRemark(app.getVerification().getRemark());
        }
        v.setAppliedAt(app.getAppliedAt());
        v.setDecidedAt(app.getDecidedAt());
        return v;
    }
}
