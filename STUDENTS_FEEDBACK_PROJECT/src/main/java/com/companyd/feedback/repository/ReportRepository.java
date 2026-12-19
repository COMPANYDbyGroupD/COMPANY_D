package com.companyd.feedback.repository;

import com.companyd.feedback.model.Report;
import java.util.ArrayList;

/**
 * Stores reports.
 * Branch: feature/d1-persistence (Edirisinghe)
 */
public interface ReportRepository {

    /** Inserts when the id is 0, otherwise updates. */
    void save(Report report);

    Report findById(long id);

    /** The latest report of a session, or null. */
    Report findBySession(long sessionId);

    /** Newest first. */
    ArrayList<Report> findAll();
}
