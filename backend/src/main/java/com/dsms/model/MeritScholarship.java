package com.dsms.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * MeritScholarship - concrete Scholarship subtype awarded based on academic
 * excellence.
 *
 * OOP note (Polymorphism): overrides {@link #calculateAmount(Student)} with
 * a merit-specific rule - the higher the CGPA above the minimum, the larger
 * the bonus on top of the base amount (rewards academic excellence).
 */
@Entity
@Table(name = "merit_scholarships")
@DiscriminatorValue("MERIT")
@Getter
@Setter
@NoArgsConstructor
public class MeritScholarship extends Scholarship {

    /** Bonus amount added per full CGPA point above the minimum requirement. */
    @Column(name = "bonus_per_cgpa_point")
    private BigDecimal bonusPerCgpaPoint = new BigDecimal("2000.00");

    @Override
    public BigDecimal calculateAmount(Student student) {
        if (!checkEligibility(student)) {
            return BigDecimal.ZERO;
        }
        BigDecimal cgpaSurplus = student.getCgpa().subtract(getMinCgpa());
        if (cgpaSurplus.compareTo(BigDecimal.ZERO) < 0) {
            cgpaSurplus = BigDecimal.ZERO;
        }
        BigDecimal bonus = cgpaSurplus.multiply(bonusPerCgpaPoint);
        return getBaseAmount().add(bonus).setScale(2, RoundingMode.HALF_UP);
    }
}
