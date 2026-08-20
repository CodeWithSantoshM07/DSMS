package com.dsms.dataloader;

import com.dsms.model.Admin;
import com.dsms.model.MeritScholarship;
import com.dsms.model.NeedBasedScholarship;
import com.dsms.model.Student;
import com.dsms.repository.AdminRepository;
import com.dsms.repository.ScholarshipRepository;
import com.dsms.repository.StudentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

/**
 * Seeds the database with demo data on startup:
 *   - one demo admin account  (admin@dsms.edu / admin123)
 *   - two sample scholarships (Merit and Need-Based)
 *   - one demo student        (student@dsms.edu / student123)
 *
 * Seeding is done through the JPA entities (rather than raw SQL in data.sql)
 * so the JOINED-inheritance discriminator column and the BCrypt password hash
 * are always correct, regardless of which database is in use. The operation
 * is idempotent: it only inserts when the repositories are empty.
 */
@Component
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final AdminRepository adminRepository;
    private final StudentRepository studentRepository;
    private final ScholarshipRepository scholarshipRepository;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(AdminRepository adminRepository,
                      StudentRepository studentRepository,
                      ScholarshipRepository scholarshipRepository,
                      PasswordEncoder passwordEncoder) {
        this.adminRepository = adminRepository;
        this.studentRepository = studentRepository;
        this.scholarshipRepository = scholarshipRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        seedAdmin();
        seedScholarships();
        seedStudent();
    }

    private void seedAdmin() {
        if (adminRepository.count() > 0) {
            return;
        }
        Admin admin = new Admin();
        admin.setName("System Administrator");
        admin.setEmail("admin@dsms.edu");
        admin.setPassword(passwordEncoder.encode("admin123"));
        admin.setRole("SUPER_ADMIN");
        adminRepository.save(admin);
        log.info("Seeded demo admin: admin@dsms.edu / admin123");
    }

    private void seedScholarships() {
        Admin admin = adminRepository.findByEmail("admin@dsms.edu").orElse(null);

        // 1. Merit Scholarship
        if (!scholarshipRepository.existsByName("Merit Scholarship")) {
            MeritScholarship s = new MeritScholarship();
            s.setName("Merit Scholarship");
            s.setDescription("For students with strong academic performance.");
            s.setBaseAmount(new BigDecimal("15000.00"));
            s.setMinCgpa(new BigDecimal("3.50"));
            s.setMaxIncome(new BigDecimal("1000000.00"));
            s.setBonusPerCgpaPoint(new BigDecimal("2000.00"));
            s.setManagedBy(admin);
            scholarshipRepository.save(s);
        }

        // 2. Need-Based Scholarship
        if (!scholarshipRepository.existsByName("Need-Based Scholarship")) {
            NeedBasedScholarship s = new NeedBasedScholarship();
            s.setName("Need-Based Scholarship");
            s.setDescription("For students from financially weaker families.");
            s.setBaseAmount(new BigDecimal("20000.00"));
            s.setMinCgpa(new BigDecimal("2.50"));
            s.setMaxIncome(new BigDecimal("250000.00"));
            s.setMaxNeedBonusPercent(new BigDecimal("0.50"));
            s.setManagedBy(admin);
            scholarshipRepository.save(s);
        }

        // 3. Merit-Cum-Means Scholarship
        if (!scholarshipRepository.existsByName("Merit-Cum-Means Scholarship")) {
            MeritScholarship s = new MeritScholarship();
            s.setName("Merit-Cum-Means Scholarship");
            s.setDescription("Based on both academic performance and family income.");
            s.setBaseAmount(new BigDecimal("25000.00"));
            s.setMinCgpa(new BigDecimal("3.20"));
            s.setMaxIncome(new BigDecimal("350000.00"));
            s.setBonusPerCgpaPoint(new BigDecimal("1500.00"));
            s.setManagedBy(admin);
            scholarshipRepository.save(s);
        }

        // 4. Women Education Scholarship
        if (!scholarshipRepository.existsByName("Women Education Scholarship")) {
            NeedBasedScholarship s = new NeedBasedScholarship();
            s.setName("Women Education Scholarship");
            s.setDescription("To encourage and support women pursuing higher education.");
            s.setBaseAmount(new BigDecimal("18000.00"));
            s.setMinCgpa(new BigDecimal("3.00"));
            s.setMaxIncome(new BigDecimal("500000.00"));
            s.setMaxNeedBonusPercent(new BigDecimal("0.40"));
            s.setManagedBy(admin);
            scholarshipRepository.save(s);
        }

        // 5. Sports Scholarship
        if (!scholarshipRepository.existsByName("Sports Scholarship")) {
            MeritScholarship s = new MeritScholarship();
            s.setName("Sports Scholarship");
            s.setDescription("For students with recognized achievements in sports.");
            s.setBaseAmount(new BigDecimal("15000.00"));
            s.setMinCgpa(new BigDecimal("2.80"));
            s.setMaxIncome(new BigDecimal("600000.00"));
            s.setBonusPerCgpaPoint(new BigDecimal("1000.00"));
            s.setManagedBy(admin);
            scholarshipRepository.save(s);
        }

        // 6. Research & Innovation Scholarship
        if (!scholarshipRepository.existsByName("Research & Innovation Scholarship")) {
            MeritScholarship s = new MeritScholarship();
            s.setName("Research & Innovation Scholarship");
            s.setDescription("For students involved in research, projects, or innovation.");
            s.setBaseAmount(new BigDecimal("30000.00"));
            s.setMinCgpa(new BigDecimal("3.40"));
            s.setMaxIncome(new BigDecimal("800000.00"));
            s.setBonusPerCgpaPoint(new BigDecimal("2500.00"));
            s.setManagedBy(admin);
            scholarshipRepository.save(s);
        }

        // 7. First-Generation Learner Scholarship
        if (!scholarshipRepository.existsByName("First-Generation Learner Scholarship")) {
            NeedBasedScholarship s = new NeedBasedScholarship();
            s.setName("First-Generation Learner Scholarship");
            s.setDescription("For students who are the first generation in their family to pursue higher education.");
            s.setBaseAmount(new BigDecimal("15000.00"));
            s.setMinCgpa(new BigDecimal("2.50"));
            s.setMaxIncome(new BigDecimal("400000.00"));
            s.setMaxNeedBonusPercent(new BigDecimal("0.30"));
            s.setManagedBy(admin);
            scholarshipRepository.save(s);
        }

        // 8. Disability Support Scholarship
        if (!scholarshipRepository.existsByName("Disability Support Scholarship")) {
            NeedBasedScholarship s = new NeedBasedScholarship();
            s.setName("Disability Support Scholarship");
            s.setDescription("For eligible students requiring educational support.");
            s.setBaseAmount(new BigDecimal("20000.00"));
            s.setMinCgpa(new BigDecimal("2.50"));
            s.setMaxIncome(new BigDecimal("500000.00"));
            s.setMaxNeedBonusPercent(new BigDecimal("0.50"));
            s.setManagedBy(admin);
            scholarshipRepository.save(s);
        }

        // 9. Rural Student Scholarship
        if (!scholarshipRepository.existsByName("Rural Student Scholarship")) {
            NeedBasedScholarship s = new NeedBasedScholarship();
            s.setName("Rural Student Scholarship");
            s.setDescription("For students from eligible rural backgrounds.");
            s.setBaseAmount(new BigDecimal("18000.00"));
            s.setMinCgpa(new BigDecimal("2.80"));
            s.setMaxIncome(new BigDecimal("300000.00"));
            s.setMaxNeedBonusPercent(new BigDecimal("0.40"));
            s.setManagedBy(admin);
            scholarshipRepository.save(s);
        }

        // 10. STEM Excellence Scholarship
        if (!scholarshipRepository.existsByName("STEM Excellence Scholarship")) {
            MeritScholarship s = new MeritScholarship();
            s.setName("STEM Excellence Scholarship");
            s.setDescription("For students pursuing Science, Technology, Engineering, or Mathematics.");
            s.setBaseAmount(new BigDecimal("22000.00"));
            s.setMinCgpa(new BigDecimal("3.50"));
            s.setMaxIncome(new BigDecimal("750000.00"));
            s.setBonusPerCgpaPoint(new BigDecimal("2000.00"));
            s.setManagedBy(admin);
            scholarshipRepository.save(s);
        }

        // Also seed original sample scholarships if not already present
        if (!scholarshipRepository.existsByName("Academic Excellence Scholarship")) {
            MeritScholarship merit = new MeritScholarship();
            merit.setName("Academic Excellence Scholarship");
            merit.setDescription("Rewards high academic performance. The higher your CGPA above the 3.5 minimum, the larger the bonus on top of the base amount.");
            merit.setBaseAmount(new BigDecimal("15000.00"));
            merit.setMinCgpa(new BigDecimal("3.50"));
            merit.setMaxIncome(new BigDecimal("1000000.00"));
            merit.setBonusPerCgpaPoint(new BigDecimal("2000.00"));
            merit.setManagedBy(admin);
            scholarshipRepository.save(merit);
        }

        if (!scholarshipRepository.existsByName("Financial Aid Scholarship")) {
            NeedBasedScholarship need = new NeedBasedScholarship();
            need.setName("Financial Aid Scholarship");
            need.setDescription("Supports students from lower-income families. The lower your annual household income (max 250000), the higher the award.");
            need.setBaseAmount(new BigDecimal("20000.00"));
            need.setMinCgpa(new BigDecimal("2.50"));
            need.setMaxIncome(new BigDecimal("250000.00"));
            need.setMaxNeedBonusPercent(new BigDecimal("0.50"));
            need.setManagedBy(admin);
            scholarshipRepository.save(need);
        }

        log.info("Seeded scholarship categories successfully");
    }

    private void seedStudent() {
        if (studentRepository.count() > 0) {
            return;
        }
        Student student = new Student();
        student.setName("Demo Student");
        student.setEmail("student@dsms.edu");
        student.setPassword(passwordEncoder.encode("student123"));
        student.setDepartment("Computer Science");
        student.setCgpa(new BigDecimal("3.80"));
        student.setIncome(new BigDecimal("180000.00"));
        studentRepository.save(student);
        log.info("Seeded demo student: student@dsms.edu / student123");
    }
}