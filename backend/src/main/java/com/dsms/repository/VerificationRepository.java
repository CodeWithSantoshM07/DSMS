package com.dsms.repository;

import com.dsms.model.Verification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

/**
 * Spring Data JPA repository for {@link Verification}.
 */
public interface VerificationRepository extends JpaRepository<Verification, Long> {

    @EntityGraph(attributePaths = {"documents"})
    Optional<Verification> findByApplication_ApplicationId(Long applicationId);

    @Query("SELECT DISTINCT v FROM Verification v LEFT JOIN FETCH v.documents WHERE v.application.applicationId = :applicationId")
    Optional<Verification> findByApplicationIdWithDocuments(@Param("applicationId") Long applicationId);
}
