package com.companyd.feedback.repository;

import com.companyd.feedback.model.AuditEntry;
import java.util.ArrayList;

/**
 * Stores the audit log. Entries are only added, never changed.
 * Branch: feature/d1-persistence (Edirisinghe)
 */
public interface AuditRepository {

    void add(AuditEntry entry);

    /** The newest entries first. */
    ArrayList<AuditEntry> findRecent(int limit);
}
