package com.dsms.service;

import com.dsms.dto.AdminApplicationRow;
import com.dsms.dto.ApplicationView;
import com.dsms.exception.BadRequestException;
import com.dsms.exception.ResourceNotFoundException;
import com.dsms.model.*;
import com.dsms.repository.ApplicationRepository;
import com.dsms.repository.ScholarshipRepository;
import com.dsms.repository.StudentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Application business logic: creating applications with an automatic
 * eligibility check, and reading applications for students vs admins.
 *
 * OOP note: the Student.applyScholarship() and Student.viewStatus() domain
 * behaviours from the class diagram are orchestrated here. Read methods are
 * transactional so lazy associations (student, scholarship, verification) are
 * available while the DTO views are built (open-in-view is disabled).
 */
@Service
public class ApplicationService {

    private final ApplicationRepository applicationRepository;
    private final StudentRepository studentRepository;
    private final ScholarshipRepository scholarshipRepository;
    private final FileStorageService fileStorageService;
    private final VerificationService verificationService;

    public ApplicationService(ApplicationRepository applicationRepository,
                              StudentRepository studentRepository,
                              ScholarshipRepository scholarshipRepository,
                              FileStorageService fileStorageService,
                              VerificationService verificationService) {
        this.applicationRepository = applicationRepository;
        this.studentRepository = studentRepository;
        this.scholarshipRepository = scholarshipRepository;
        this.fileStorageService = fileStorageService;
        this.verificationService = verificationService;
    }

    /**
     * Submits a new application. Stores the uploaded documents, runs the
     * automatic eligibility check and the polymorphic amount calculation
     * BEFORE an admin ever reviews the application.
     */
    @Transactional
    public ApplicationView apply(Long studentId, Long scholarshipId, String studentName, List<MultipartFile> files) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with id " + studentId));
        Scholarship scholarship = scholarshipRepository.findById(scholarshipId)
                .orElseThrow(() -> new ResourceNotFoundException("Scholarship not found with id " + scholarshipId));

        if (studentName != null && !studentName.trim().isEmpty()) {
            student.setName(studentName.trim());
            student = studentRepository.save(student);
        }

        // Automatic eligibility flag - the system decides, the admin only verifies later.
        boolean eligible = scholarship.checkEligibility(student);
        // Polymorphic: dispatched to MeritScholarship or NeedBasedScholarship.calculateAmount().
        BigDecimal calculatedAmount = scholarship.calculateAmount(student);

        Application application = new Application();
        application.setStudent(student);
        application.setScholarship(scholarship);
        application.setEligible(eligible);
        application.setCalculatedAmount(calculatedAmount);
        application.setStatus(ApplicationStatus.PENDING);
        application.setRemark(null);

        application = applicationRepository.save(application);

        // Attach a Verification record holding the uploaded document references.
        List<String> storedNames = new ArrayList<>();
        if (files != null) {
            for (MultipartFile f : files) {
                if (f != null && !f.isEmpty()) {
                    storedNames.add(fileStorageService.store(f));
                }
            }
        }
        verificationService.createForApplication(application, storedNames);

        return ApplicationView.from(application);
    }

    @Transactional
    public ApplicationView apply(Long studentId, Long scholarshipId, List<MultipartFile> files) {
        return apply(studentId, scholarshipId, null, files);
    }

    /** Students can only see their own applications (enforcement in service). */
    @Transactional(readOnly = true)
    public List<ApplicationView> getForStudent(Long studentId) {
        return applicationRepository.findByStudent_StudentId(studentId).stream()
                .map(ApplicationView::from)
                .collect(Collectors.toList());
    }

    /** Admin dashboard rows: every application with its uploaded documents. */
    @Transactional(readOnly = true)
    public List<AdminApplicationRow> getAllRows() {
        List<Application> apps = applicationRepository.findAllWithDetails();
        List<AdminApplicationRow> rows = new ArrayList<>();
        for (Application app : apps) {
            List<String> docNames = verificationService.getDocumentNames(app.getApplicationId());
            rows.add(AdminApplicationRow.from(app, new ArrayList<>(docNames)));
        }
        return rows;
    }

    /** Owner-scoped single view for a student (view built inside the transaction). */
    @Transactional(readOnly = true)
    public ApplicationView getViewForStudent(Long applicationId, Long studentId) {
        Application app = getEntity(applicationId);
        if (app.getStudent() == null || !app.getStudent().getStudentId().equals(studentId)) {
            throw new ResourceNotFoundException("Application not found");
        }
        return ApplicationView.from(app);
    }

    public Application getEntity(Long applicationId) {
        return applicationRepository.findById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found with id " + applicationId));
    }

    /** Owner check: ensure the application belongs to the requesting student. */
    public void assertOwnedByStudent(Long applicationId, Long studentId) {
        Application app = getEntity(applicationId);
        if (app.getStudent() == null || !app.getStudent().getStudentId().equals(studentId)) {
            throw new ResourceNotFoundException("Application not found");
        }
    }

    /** Document file names for the verification view (admin). */
    public List<String> getDocumentsForApplication(Long applicationId) {
        return verificationService.getDocumentNames(applicationId);
    }
}
