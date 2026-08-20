package com.dsms.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * NeedBasedScholarship - concrete Scholarship subtype awarded based on
 * financial need.
 *
 * OOP note (Polymorphism): overrides {@link #calculateAmount(Student)} with
 * a need-specific rule - the lower the student's income relative to the
 * maximum allowed, the larger the award (helps students with greater need).
 */
@Entity
@Table(name = "need_based_scholarships")
@DiscriminatorValue("NEED_BASED")
@Getter
@Setter
@NoArgsConstructor
public class NeedBasedScholarship extends Scholarship {

    /** Extra percentage (0-1) of base amount awarded for lowest-income cases. */
    @Column(name = "max_need_bonus_percent")
    private BigDecimal maxNeedBonusPercent = new BigDecimal("0.50");

    @Override
    public BigDecimal calculateAmount(Student student) {
        if (!checkEligibility(student)) {
            return BigDecimal.ZERO;
        }
        BigDecimal maxIncome = getMaxIncome();
        if (maxIncome.compareTo(BigDecimal.ZERO) == 0) {
            return getBaseAmount().setScale(2, RoundingMode.HALF_UP);
        }
        // needRatio: how far below the income ceiling the student is (0..1)
        BigDecimal incomeGap = maxIncome.subtract(student.getIncome());
        if (incomeGap.compareTo(BigDecimal.ZERO) < 0) {
            incomeGap = BigDecimal.ZERO;
        }
        BigDecimal needRatio = incomeGap.divide(maxIncome, 4, RoundingMode.HALF_UP);
        if (needRatio.compareTo(BigDecimal.ONE) > 0) {
            needRatio = BigDecimal.ONE;
        }
        BigDecimal bonus = getBaseAmount().multiply(maxNeedBonusPercent).multiply(needRatio);
        return getBaseAmount().add(bonus).setScale(2, RoundingMode.HALF_UP);
    }
}
