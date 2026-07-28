package com.smart.tutor.frontend.repository;

import com.smart.tutor.frontend.projection.StudentSummaryProjection;
import com.smart.tutor.model.Student;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * A second, additive repository over the existing {@code Student} entity, scoped to the frontend
 * integration layer's read-only, paginated/searchable/projected listing needs. Deliberately does
 * not touch {@code com.smart.tutor.repository.StudentRepository} -- adding a sibling repository
 * interface for a different query shape is the least invasive way to extend read access to an
 * existing entity without modifying already-completed, already-tested code.
 */
public interface FrontendStudentRepository extends JpaRepository<Student, Long> {

    @Query("SELECT s.id AS id, s.name AS name, s.email AS email, s.learningStyle AS learningStyle "
            + "FROM Student s "
            + "WHERE (:query IS NULL OR LOWER(s.name) LIKE LOWER(CONCAT('%', :query, '%')) "
            + "       OR LOWER(s.email) LIKE LOWER(CONCAT('%', :query, '%'))) "
            + "AND (:learningStyle IS NULL OR s.learningStyle = :learningStyle)")
    Page<StudentSummaryProjection> search(@Param("query") String query,
                                           @Param("learningStyle") String learningStyle,
                                           Pageable pageable);
}
