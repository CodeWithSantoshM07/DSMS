package com.dsms.service;

import com.dsms.dto.ApplicationView;
import com.dsms.dto.ReportResponse;
import com.dsms.exception.BadRequestException;
import com.dsms.exception.ResourceNotFoundException;
import com.dsms.model.Admin;
import com.dsms.model.Application;
import com.dsms.model.ApplicationStatus;
import com.dsms.model.VerificationStatus;
import com.dsms.repository.ApplicationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Implements the Admin.approveScholarship() and Admin.generateReport() domain
 * behaviours from the UML diagram. Only admins may change an application's
 * final status - enforced here in the business layer.
 */
@Service
public class ReportService {

    private final ApplicationRepository applicationRepository;

    public ReportService(ApplicationRepository applicationRepository) {
        this.applicationRepository = applicationRepository;
    }

    /**
     * Admin approves or rejects an application's final award decision
     * (after documents have been verified). Uses the already-calculated
     * polymorphic amount from apply time. Returns the view built inside the
     * transaction (so lazy associations are safely loaded).
     */
    @Transactional
    public ApplicationView decideApplication(Long applicationId, Admin admin, String action, String remark) {
        Application app = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found with id " + applicationId));

        String normalized = action.trim().toUpperCase();
        switch (normalized) {
            case "APPROVE" -> {
                if (app.getStatus() == ApplicationStatus.APPROVED) {
                    throw new BadRequestException("Application is already approved");
                }
                app.setStatus(ApplicationStatus.APPROVED);
                app.setDecidedAt(LocalDateTime.now());
                if (app.getVerification() != null) {
                    app.getVerification().setStatus(VerificationStatus.VERIFIED);
                }
            }
            case "REJECT" -> {
                if (app.getStatus() == ApplicationStatus.REJECTED) {
                    throw new BadRequestException("Application is already rejected");
                }
                app.setStatus(ApplicationStatus.REJECTED);
                app.setDecidedAt(LocalDateTime.now());
            }
            default -> throw new BadRequestException("Invalid action. Use APPROVE or REJECT.");
        }

        String audit = "[by " + admin.getName() + "]";
        app.setRemark((remark == null || remark.isBlank() ? "" : remark + " ") + audit);
        applicationRepository.save(app);
        return ApplicationView.from(app);
    }

    /** Aggregated summary counts and total allocated amount for the Reports page. */
    public ReportResponse generateSummary() {
        ReportResponse r = new ReportResponse();
        r.setTotalApplications(applicationRepository.count());
        r.setApprovedCount(applicationRepository.countByStatus(ApplicationStatus.APPROVED));
        r.setRejectedCount(applicationRepository.countByStatus(ApplicationStatus.REJECTED));
        r.setPendingCount(applicationRepository.countByStatus(ApplicationStatus.PENDING));
        r.setUnderVerificationCount(applicationRepository.countByStatus(ApplicationStatus.UNDER_VERIFICATION));

        BigDecimal totalAllocated = applicationRepository.findAll().stream()
                .filter(a -> a.getStatus() == ApplicationStatus.APPROVED && a.getCalculatedAmount() != null)
                .map(Application::getCalculatedAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        r.setTotalAmountAllocated(totalAllocated);
        return r;
    }
}
