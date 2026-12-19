package com.companyd.feedback.repository;

import com.companyd.feedback.model.Semester;
import java.util.ArrayList;

/**
 * Stores semesters.
 * Branch: feature/d1-persistence (Edirisinghe)
 */
public interface SemesterRepository {

    ArrayList<Semester> findAll();

    Semester findById(long id);

    void insert(Semester semester);
}
