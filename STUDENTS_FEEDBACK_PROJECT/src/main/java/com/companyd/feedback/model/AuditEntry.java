package com.companyd.feedback.model;

import java.time.LocalDateTime;

/**
 * One line of the audit log: who did what and when (FR19).
 * Immutable: all fields are final and there are no setters (except the database id).
 * Branch: feature/d1-domain-model (Galabada)
 */
public class AuditEntry {

    private long id;
    private final LocalDateTime timestamp;
    private final String actor;
    private final String entityType;
    private final String entityId;
    private final String action;
    private final String oldValue;
    private final String newValue;
    private final String details;

    public AuditEntry(LocalDateTime timestamp, String actor, String entityType, String entityId,
                      String action, String oldValue, String newValue, String details) {
        this.timestamp = timestamp;
        this.actor = actor;
        this.entityType = entityType;
        this.entityId = entityId;
        this.action = action;
        this.oldValue = oldValue;
        this.newValue = newValue;
        this.details = details;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public String getActor() {
        return actor;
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

    public String getDetails() {
        return details;
    }
}
