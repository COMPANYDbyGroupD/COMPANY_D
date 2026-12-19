package com.companyd.feedback.repository;

import com.companyd.feedback.model.CourseModule;
import java.util.ArrayList;

/**
 * Stores course modules.
 * Branch: feature/d1-persistence (Edirisinghe)
 */
public interface ModuleRepository {

    ArrayList<CourseModule> findAll();

    CourseModule findByCode(String code);

    void insert(CourseModule module);

    void update(CourseModule module);
}
