package com.dsms.repository;

import com.dsms.model.Application;
import com.dsms.model.ApplicationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

/**
 * Spring Data JPA repository for {@link Application}.
 */
public interface ApplicationRepository extends JpaRepository<Application, Long> {

    @Query("SELECT DISTINCT a FROM Application a LEFT JOIN FETCH a.student LEFT JOIN FETCH a.scholarship LEFT JOIN FETCH a.verification")
    List<Application> findAllWithDetails();

    List<Application> findByStudent_StudentId(Long studentId);

    List<Application> findByStatus(ApplicationStatus status);

    long countByStatus(ApplicationStatus status);
}
