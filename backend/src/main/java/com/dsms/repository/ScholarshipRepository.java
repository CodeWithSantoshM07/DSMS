package com.dsms.repository;

import com.dsms.model.Scholarship;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Spring Data JPA repository for {@link Scholarship}. Because Scholarship is
 * an abstract JPA entity (JOINED inheritance), Spring Data JPA transparently
 * returns the correct concrete subtype (MeritScholarship / NeedBasedScholarship)
 * for each row - a nice example of polymorphism at the persistence layer too.
 */
public interface ScholarshipRepository extends JpaRepository<Scholarship, Long> {
    boolean existsByName(String name);
}

