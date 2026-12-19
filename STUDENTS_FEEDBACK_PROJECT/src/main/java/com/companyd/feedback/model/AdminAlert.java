package com.companyd.feedback.model;

import java.time.LocalDateTime;

/**
 * A warning shown on the Administrator dashboard, for example "email failed" (FR15, FR21).
 * Branch: feature/d1-domain-model (Galabada)
 */
public class AdminAlert {

    private long id;
    private final String category;
    private final String message;
    private final LocalDateTime createdAt;
    private boolean acknowledged;

    public AdminAlert(String category, String message, LocalDateTime createdAt) {
        this.category = category;
        this.message = message;
        this.createdAt = createdAt;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getCategory() {
        return category;
    }

    public String getMessage() {
        return message;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public boolean isAcknowledged() {
        return acknowledged;
    }

    public void setAcknowledged(boolean acknowledged) {
        this.acknowledged = acknowledged;
    }
}
