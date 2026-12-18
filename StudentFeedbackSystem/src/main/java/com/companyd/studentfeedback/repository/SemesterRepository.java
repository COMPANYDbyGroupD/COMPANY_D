package com.companyd.studentfeedback.repository;

import com.companyd.studentfeedback.model.Semester;
import org.springframework.data.jpa.repository.JpaRepository;

/** Data access for semesters. */
public interface SemesterRepository extends JpaRepository<Semester, Long> {

    /**
     * Whether a semester name is taken.
     *
     * @param name semester label
     * @return true if it exists
     */
    boolean existsByName(String name);
}
