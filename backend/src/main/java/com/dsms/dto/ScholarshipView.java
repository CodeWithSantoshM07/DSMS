package com.dsms.dto;

import com.dsms.model.Scholarship;
import com.dsms.model.Student;
import lombok.*;

import java.math.BigDecimal;

/**
 * View of a single scholarship with the student's eligibility flag and the
 * polymorphically computed amount, used on the student dashboard.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ScholarshipView {

    private Long scholarshipId;
    private String name;
    private String type;
    private String description;
    private BigDecimal baseAmount;
    private BigDecimal minCgpa;
    private BigDecimal maxIncome;
    private boolean eligible;
    private BigDecimal calculatedAmount;

    /**
     * Builds the view and checks eligibility against a (possibly null)
     * student, computing the amount via the polymorphic calculateAmount().
     */
    public static ScholarshipView from(Scholarship s, Student student) {
        ScholarshipView v = new ScholarshipView();
        v.setScholarshipId(s.getScholarshipId());
        v.setName(s.getName());
        v.setType(s.getType());
        v.setDescription(s.getDescription());
        v.setBaseAmount(s.getBaseAmount());
        v.setMinCgpa(s.getMinCgpa());
        v.setMaxIncome(s.getMaxIncome());

        if (student != null) {
            v.setEligible(s.checkEligibility(student));
            v.setCalculatedAmount(s.calculateAmount(student));
        } else {
            v.setEligible(false);
            v.setCalculatedAmount(BigDecimal.ZERO);
        }
        return v;
    }
}
