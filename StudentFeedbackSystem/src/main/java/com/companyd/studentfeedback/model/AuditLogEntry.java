package com.companyd.studentfeedback.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

/**
 * Audit record of a staff action or status change: who, when, what (FR19).
 * Never contains student-identifying data; submissions are not audited.
 */
@Entity
@Table(name = "audit_log")
public class AuditLogEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "entity_type", nullable = false, length = 40)
    private String entityType;

    @Column(name = "entity_id", nullable = false, length = 40)
    private String entityId;

    @Column(nullable = false, length = 60)
    private String action;

    @Column(name = "old_value", length = 40)
    private String oldValue;

    @Column(name = "new_value", length = 40)
    private String newValue;

    @Column(nullable = false, length = 60)
    private String actor;

    @Column(length = 500)
    private String details;

    @Column(nullable = false)
    private LocalDateTime timestamp;

    /** Required by JPA. */
    protected AuditLogEntry() {
    }

    /**
     * Creates an entry stamped with the current time.
     *
     * @param entityType kind of record, e.g. REPORT
     * @param entityId   record ID
     * @param action     what happened
     * @param oldValue   previous status, may be null
     * @param newValue   new status, may be null
     * @param actor      staff username or SYSTEM
     * @param details    free text, never student data
     */
    public AuditLogEntry(String entityType, String entityId, String action, String oldValue,
                         String newValue, String actor, String details) {
        this.entityType = entityType;
        this.entityId = entityId;
        this.action = action;
        this.oldValue = oldValue;
        this.newValue = newValue;
        this.actor = actor;
        this.details = details;
        this.timestamp = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public String getEntityType() {
        return entityType;
    }

    public String getEntityId() {
        return entityId;
    }

    public String getAction() {
        return action;
    }

    public String getOldValue() {
        return oldValue;
    }

    public String getNewValue() {
        return newValue;
    }

    public String getActor() {
        return actor;
    }

    public String getDetails() {
        return details;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }
}
