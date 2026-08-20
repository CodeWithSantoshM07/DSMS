package com.dsms.dto;

import com.dsms.model.Verification;
import com.dsms.model.VerificationStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Transfer Object for Verification entity to avoid Jackson serialization
 * of uninitialized Hibernate lazy proxies (no Session error).
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class VerificationDTO {

    private Long verificationId;
    private Long applicationId;
    private VerificationStatus status;
    private String remark;
    private List<String> documents = new ArrayList<>();
    private Long validatedByAdminId;
    private String validatedByAdminName;
    private LocalDateTime verifiedAt;

    public static VerificationDTO from(Verification v) {
        if (v == null) {
            return null;
        }
        VerificationDTO dto = new VerificationDTO();
        dto.setVerificationId(v.getVerificationId());
        if (v.getApplication() != null) {
            dto.setApplicationId(v.getApplication().getApplicationId());
        }
        dto.setStatus(v.getStatus());
        dto.setRemark(v.getRemark());
        if (v.getDocuments() != null) {
            // Force copy into a plain ArrayList to avoid passing Hibernate PersistentBag proxy outside transaction
            dto.setDocuments(new ArrayList<>(v.getDocuments()));
        }
        if (v.getValidatedBy() != null) {
            dto.setValidatedByAdminId(v.getValidatedBy().getAdminId());
            dto.setValidatedByAdminName(v.getValidatedBy().getName());
        }
        dto.setVerifiedAt(v.getVerifiedAt());
        return dto;
    }
}
