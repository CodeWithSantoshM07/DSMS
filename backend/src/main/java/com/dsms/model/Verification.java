package com.dsms.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Verification - holds the uploaded document references for a single
 * Application and tracks the admin's document-verification decision.
 *
 * Relationships from the UML diagram:
 *  - Application verified by Verification (one-to-one, owning side here)
 *  - Admin validates Verification records (validatedBy)
 */
@Entity
@Table(name = "verifications")
@Getter
@Setter
@NoArgsConstructor
public class Verification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "verification_id")
    private Long verificationId;

    @JsonIgnore
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "application_id", nullable = false, unique = true)
    private Application application;

    /** File paths/references of uploaded documents (income certificate, mark sheet, etc.). */
    @ElementCollection
    @CollectionTable(name = "verification_documents", joinColumns = @JoinColumn(name = "verification_id"))
    @Column(name = "document_path")
    private List<String> documents = new ArrayList<>();

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private VerificationStatus status = VerificationStatus.PENDING;

    @Column(length = 500)
    private String remark;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "validated_by_admin_id")
    private Admin validatedBy;

    @Column(name = "verified_at")
    private LocalDateTime verifiedAt;

    /** verifyDocuments() - conceptual OOAD behaviour; implementation in VerificationService. */
    public void verifyDocuments() {
        // Delegated to VerificationService.decide()
    }

    /** updateStatus() - conceptual OOAD behaviour; implementation in VerificationService. */
    public void updateStatus() {
        // Delegated to VerificationService.decide()
    }
}
