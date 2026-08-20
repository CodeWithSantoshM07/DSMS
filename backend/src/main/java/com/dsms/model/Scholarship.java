package com.dsms.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * Scholarship - abstract base class for all scholarship types.
 *
 * OOP note (Inheritance & Polymorphism): this class is the root of an
 * inheritance hierarchy (JOINED strategy -> a "scholarships" table plus a
 * per-subtype table holding subtype-specific columns). Subclasses
 * {@link MeritScholarship} and {@link NeedBasedScholarship} override
 * {@link #calculateAmount(Student)} with different business rules, which is
 * a direct example of runtime polymorphism: calling calculateAmount() on a
 * Scholarship reference invokes the correct subclass implementation
 * depending on the actual object type, without the caller needing to know
 * which subtype it is.
 */
@Entity
@Table(name = "scholarships")
@Inheritance(strategy = InheritanceType.JOINED)
@DiscriminatorColumn(name = "scholarship_type", discriminatorType = DiscriminatorType.STRING)
@Getter
@Setter
@NoArgsConstructor
public abstract class Scholarship {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "scholarship_id")
    private Long scholarshipId;

    @NotBlank
    @Column(nullable = false)
    private String name;

    @NotBlank
    @Column(nullable = false, length = 1000)
    private String description;

    /** Base amount before any subclass-specific adjustment. */
    @NotNull
    @DecimalMin("0.0")
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal baseAmount;

    /** Minimum CGPA required to be eligible (criteria.minCgpa in the UML). */
    @NotNull
    @DecimalMin("0.0")
    @Column(name = "min_cgpa", nullable = false, precision = 4, scale = 2)
    private BigDecimal minCgpa;

    /** Maximum household income allowed to be eligible (criteria.maxIncome). */
    @NotNull
    @DecimalMin("0.0")
    @Column(name = "max_income", nullable = false, precision = 12, scale = 2)
    private BigDecimal maxIncome;

    /** Scholarship managed-by Admin relationship from the UML diagram. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "managed_by_admin_id")
    @JsonIgnore
    private Admin managedBy;

    /**
     * checkEligibility(Student) - common eligibility rule shared by every
     * scholarship type: student's CGPA must be >= minCgpa and income must be
     * <= maxIncome. Concrete in the base class since the rule does not vary
     * by subtype (only the awarded amount does).
     */
    public boolean checkEligibility(Student student) {
        if (student == null || student.getCgpa() == null || student.getIncome() == null) {
            return false;
        }
        boolean cgpaOk = student.getCgpa().compareTo(this.minCgpa) >= 0;
        boolean incomeOk = student.getIncome().compareTo(this.maxIncome) <= 0;
        return cgpaOk && incomeOk;
    }

    /** calculateAmount(Student) - overridden polymorphically by each subclass. */
    public abstract BigDecimal calculateAmount(Student student);

    /** Discriminator-friendly human readable type label, e.g. "Merit". */
    @Transient
    public String getType() {
        if (this instanceof MeritScholarship) return "Merit";
        if (this instanceof NeedBasedScholarship) return "Need-Based";
        return "General";
    }
}
