package com.companyd.studentfeedback.service;

import com.companyd.studentfeedback.model.AuditLogEntry;
import com.companyd.studentfeedback.repository.AuditLogRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Records who did what and when (FR19). Only staff actions and status changes are logged. */
@Service
public class AuditLogService {

    private final AuditLogRepository repository;

    /**
     * Creates the service.
     *
     * @param repository audit log repository
     */
    public AuditLogService(AuditLogRepository repository) {
        this.repository = repository;
    }

    /**
     * Adds an entry.
     *
     * @param entityType kind of record
     * @param entityId   record ID
     * @param action     what happened
     * @param oldValue   previous status, may be null
     * @param newValue   new status, may be null
     * @param actor      staff username or SYSTEM
     * @param details    free text with no student data
     * @return the saved entry
     */
    @Transactional
    public AuditLogEntry record(String entityType, Object entityId, String action, String oldValue,
                                String newValue, String actor, String details) {
        return repository.save(new AuditLogEntry(entityType, String.valueOf(entityId), action, oldValue,
                newValue, actor == null ? "SYSTEM" : actor, details));
    }

    /**
     * Latest entries.
     *
     * @return up to 200 entries, newest first
     */
    @Transactional(readOnly = true)
    public List<AuditLogEntry> latest() {
        return repository.findTop200ByOrderByIdDesc();
    }

    /**
     * History of one record.
     *
     * @param entityType kind of record
     * @param entityId   record ID
     * @return entries in time order
     */
    @Transactional(readOnly = true)
    public List<AuditLogEntry> historyOf(String entityType, Object entityId) {
        return repository.findByEntityTypeAndEntityIdOrderByIdAsc(entityType, String.valueOf(entityId));
    }
}
