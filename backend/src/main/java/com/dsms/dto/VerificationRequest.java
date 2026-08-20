package com.dsms.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

/**
 * Request payload for an admin's verification decision on a single
 * application (VERIFIED or REJECTED with an optional remark).
 */
@Data
public class VerificationRequest {

    @NotNull(message = "Verification decision is required")
    private String decision; // "VERIFIED" | "REJECTED"

    @Size(max = 500, message = "Remark cannot exceed 500 characters")
    private String remark;
}
