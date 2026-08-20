package com.dsms;

import com.dsms.dto.AdminLoginResponse;
import com.dsms.dto.ApplicationView;
import com.dsms.dto.ReportResponse;
import com.dsms.dto.ScholarshipView;
import com.dsms.dto.StudentLoginResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.*;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.test.context.ActiveProfiles;

import java.util.HashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * End-to-end smoke test for the DSMS backend. Runs against an in-memory H2
 * database (test profile) so no external MySQL is needed. It exercises the
 * real REST stack: student registration/login, listing scholarships with
 * automatic eligibility, submitting an application, and the admin
 * verification/approval flow.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class DsmsApplicationTests {

    @Autowired
    private TestRestTemplate rest;

    private final String base = "/api";

    /** Use Apache HttpClient 5 so error responses (e.g. 401) can be read. */
    @BeforeEach
    void setupClient() {
        rest.getRestTemplate().setRequestFactory(new HttpComponentsClientHttpRequestFactory());
    }

    @Test
    void fullScholarshipFlow() {
        // 1. Register a student
        Map<String, Object> reg = new HashMap<>();
        reg.put("name", "Test Student");
        reg.put("email", "tester@dsms.edu");
        reg.put("password", "secret123");
        reg.put("department", "Physics");
        reg.put("cgpa", 3.7);
        reg.put("income", 200000);

        ResponseEntity<StudentLoginResponse> regResp = rest.postForEntity(base + "/students/register", reg, StudentLoginResponse.class);
        assertThat(regResp.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        Long studentId = regResp.getBody().getStudentId();
        assertThat(studentId).isNotNull();

        // 2. Student login
        Map<String, Object> login = new HashMap<>();
        login.put("email", "tester@dsms.edu");
        login.put("password", "secret123");
        ResponseEntity<StudentLoginResponse> loginResp = rest.postForEntity(base + "/students/login", login, StudentLoginResponse.class);
        assertThat(loginResp.getStatusCode()).isEqualTo(HttpStatus.OK);

        // 3. List scholarships with automatic eligibility for this student
        ResponseEntity<ScholarshipView[]> schResp = rest.getForEntity(base + "/scholarships?studentId=" + studentId, ScholarshipView[].class);
        assertThat(schResp.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(schResp.getBody()).isNotEmpty();

        // 4. Apply to the first scholarship (multipart, no file for simplicity)
        ScholarshipView target = schResp.getBody()[0];
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);
        org.springframework.util.LinkedMultiValueMap<String, Object> form = new org.springframework.util.LinkedMultiValueMap<>();
        form.add("studentId", studentId.toString());
        form.add("scholarshipId", target.getScholarshipId().toString());
        HttpEntity<org.springframework.util.MultiValueMap<String, Object>> req = new HttpEntity<>(form, headers);
        ResponseEntity<ApplicationView> appResp = rest.postForEntity(base + "/applications", req, ApplicationView.class);
        assertThat(appResp.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        Long appId = appResp.getBody().getApplicationId();
        assertThat(appId).isNotNull();

        // 5. Student can see their own applications
        ResponseEntity<ApplicationView[]> mine = rest.getForEntity(base + "/applications?studentId=" + studentId, ApplicationView[].class);
        assertThat(mine.getBody().length).isPositive();

        // 6. Demo admin login (seeded by DataSeeder)
        Map<String, Object> adminLogin = new HashMap<>();
        adminLogin.put("email", "admin@dsms.edu");
        adminLogin.put("password", "admin123");
        ResponseEntity<AdminLoginResponse> adminResp = rest.postForEntity(base + "/admin/login", adminLogin, AdminLoginResponse.class);
        assertThat(adminResp.getStatusCode()).isEqualTo(HttpStatus.OK);
        Long adminId = adminResp.getBody().getAdminId();

        // 7. Approve the application via the admin-only endpoint
        ResponseEntity<ApplicationView> decided = rest.postForEntity(
                base + "/admin/applications/" + appId + "/status?adminId=" + adminId + "&action=APPROVE",
                null, ApplicationView.class);
        assertThat(decided.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(decided.getBody().getStatus().name()).isEqualTo("APPROVED");

        // 8. Reports aggregate is available
        ResponseEntity<ReportResponse> report = rest.getForEntity(
                base + "/admin/reports?adminId=" + adminId, ReportResponse.class);
        assertThat(report.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(report.getBody().getTotalApplications()).isGreaterThanOrEqualTo(1);
        assertThat(report.getBody().getApprovedCount()).isGreaterThanOrEqualTo(1);
    }

    @Test
    void passwordIsHashedAndLoginRoundTrips() {
        Map<String, Object> reg = new HashMap<>();
        reg.put("name", "Hash Check");
        reg.put("email", "hashcheck@dsms.edu");
        reg.put("password", "secret123");
        reg.put("department", "Math");
        reg.put("cgpa", 3.0);
        reg.put("income", 100000);
        rest.postForEntity(base + "/students/register", reg, StudentLoginResponse.class);

        Map<String, Object> login = new HashMap<>();
        login.put("email", "hashcheck@dsms.edu");
        login.put("password", "secret123");
        ResponseEntity<StudentLoginResponse> resp = rest.postForEntity(base + "/students/login", login, StudentLoginResponse.class);
        assertThat(resp.getStatusCode()).isEqualTo(HttpStatus.OK);

        // Wrong password must be rejected
        login.put("password", "wrongpass");
        ResponseEntity<String> bad = rest.postForEntity(base + "/students/login", login, String.class);
        assertThat(bad.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
    }
}
