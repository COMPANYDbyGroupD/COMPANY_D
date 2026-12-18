package com.companyd.studentfeedback.repository;

import com.companyd.studentfeedback.model.AuditLogEntry;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/** Data access for the audit log. */
public interface AuditLogRepository extends JpaRepository<AuditLogEntry, Long> {

    /**
     * Latest 200 entries.
     *
     * @return entries, newest first
     */
    List<AuditLogEntry> findTop200ByOrderByIdDesc();

    /**
     * Entries for one record.
     *
     * @param entityType kind of record
     * @param entityId   record ID
     * @return entries in time order
     */
    List<AuditLogEntry> findByEntityTypeAndEntityIdOrderByIdAsc(String entityType, String entityId);
}
