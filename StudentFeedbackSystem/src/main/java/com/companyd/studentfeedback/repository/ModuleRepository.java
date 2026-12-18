package com.companyd.studentfeedback.repository;

import com.companyd.studentfeedback.model.CourseModule;
import org.springframework.data.jpa.repository.JpaRepository;

/** Data access for course modules, keyed by module code. */
public interface ModuleRepository extends JpaRepository<CourseModule, String> {
}
