package com.dsms.service;

import com.dsms.dto.ApplicationView;
import com.dsms.dto.VerificationDTO;
import com.dsms.exception.BadRequestException;
import com.dsms.exception.ResourceNotFoundException;
import com.dsms.model.*;
import com.dsms.repository.VerificationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Verification business logic. Implements the "Application verified by
 * Verification" and "Admin validates Verification" relationships.
 *
 * Only an Admin (passed as validatedBy) may change verification status -
 * this is enforced here, in the service layer.
 */
@Service
public class VerificationService {

    private final VerificationRepository verificationRepository;

    public VerificationService(VerificationRepository verificationRepository) {
        this.verificationRepository = verificationRepository;
    }

    /** Creates the one-to-one Verification record tied to a new application. */
    public void createForApplication(Application application, List<String> documents) {
        Verification verification = new Verification();
        verification.setApplication(application);
        verification.setDocuments(documents);
        verification.setStatus(VerificationStatus.PENDING);
        application.setVerification(verification);
        verificationRepository.save(verification);
    }

    /** Returns the stored document file names for an application. Safely copied inside transaction to prevent lazy proxy serialization issues. */
    @Transactional(readOnly = true)
    public List<String> getDocumentNames(Long applicationId) {
        return verificationRepository.findByApplication_ApplicationId(applicationId)
                .map(v -> {
                    List<String> docs = v.getDocuments();
                    return docs != null ? new ArrayList<>(docs) : new ArrayList<String>();
                })
                .orElseGet(ArrayList::new);
    }

    /** Retrieves the VerificationDTO for a given application ID. */
    @Transactional(readOnly = true)
    public VerificationDTO getVerificationForApplication(Long applicationId) {
        Verification verification = verificationRepository.findByApplication_ApplicationId(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException("Verification not found for application " + applicationId));
        return VerificationDTO.from(verification);
    }

    /**
     * Admin decides whether the uploaded documents are VERIFIED or REJECTED,
     * optionally with a remark. Only admins may call this endpoint/action.
     * Also advances the parent application status (Under Verification).
     * The returned view is built inside the transaction so lazy associations
     * (student, scholarship) are safely loaded.
     */
    @Transactional
    public ApplicationView decide(Long applicationId, Admin admin, String decision, String remark) {
        Verification verification = verificationRepository.findByApplication_ApplicationId(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException("Verification not found for application " + applicationId));

        VerificationStatus target;
        try {
            target = VerificationStatus.valueOf(decision.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new BadRequestException("Invalid decision. Use VERIFIED or REJECTED.");
        }
        if (target == VerificationStatus.PENDING) {
            throw new BadRequestException("Decision cannot be PENDING");
        }

        verification.setStatus(target);
        verification.setRemark(remark);
        verification.setValidatedBy(admin);
        verification.setVerifiedAt(LocalDateTime.now());

        // Automatically advance the application status alongside verification.
        Application app = verification.getApplication();
        if (app != null) {
            if (target == VerificationStatus.VERIFIED) {
                app.setStatus(ApplicationStatus.UNDER_VERIFICATION);
            } else {
                app.setStatus(ApplicationStatus.REJECTED);
                app.setDecidedAt(LocalDateTime.now());
            }
        }

        verificationRepository.save(verification);
        return ApplicationView.from(app);
    }
}
