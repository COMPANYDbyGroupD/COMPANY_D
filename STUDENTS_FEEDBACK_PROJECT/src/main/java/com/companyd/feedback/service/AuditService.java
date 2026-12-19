package com.companyd.feedback.service;

import com.companyd.feedback.model.AuditEntry;
import com.companyd.feedback.repository.AuditRepository;
import java.time.LocalDateTime;
import java.util.ArrayList;

/**
 * Writes the audit log: who changed what and when (FR19).
 * Never write student data here (no codes, no answers).
 * Branch: feature/d2-email-notification (Tharana)
 */
public class AuditService {

    private final AuditRepository repository;

    public AuditService(AuditRepository repository) {
        this.repository = repository;
    }

    /** synchronized: the email thread and web requests may write at the same time. */
    public synchronized void log(String actor, String entityType, String entityId, String action,
                                 String oldValue, String newValue, String details) {
        repository.add(new AuditEntry(LocalDateTime.now(), actor, entityType, entityId, action,
                oldValue, newValue, details));
    }

    public ArrayList<AuditEntry> recent(int limit) {
        return repository.findRecent(limit);
    }
}
