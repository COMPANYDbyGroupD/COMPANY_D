package com.companyd.feedback.repository;

import com.companyd.feedback.model.AdminAlert;
import java.util.ArrayList;

/**
 * Stores alerts for the Administrator.
 * Branch: feature/d1-persistence (Edirisinghe)
 */
public interface AlertRepository {

    void add(AdminAlert alert);

    /** Alerts not yet dismissed, newest first. */
    ArrayList<AdminAlert> findOpen();

    void acknowledge(long id);
}
