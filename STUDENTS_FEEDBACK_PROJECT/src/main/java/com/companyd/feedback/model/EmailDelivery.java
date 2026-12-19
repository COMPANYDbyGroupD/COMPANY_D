package com.companyd.feedback.model;

import java.time.LocalDateTime;

/**
 * Record of sending one approved report to a lecturer.
 * Branch: feature/d1-domain-model (Galabada)
 */
public class EmailDelivery {

    private long id;
    private final long reportId;
    private final String recipient;
    private DeliveryStatus status = DeliveryStatus.PENDING;
    private int attempts;
    private LocalDateTime lastAttemptAt;
    private String lastError;

    public EmailDelivery(long reportId, String recipient) {
        this.reportId = reportId;
        this.recipient = recipient;
    }

    /** Called before every try. */
    public void recordAttempt(LocalDateTime when) {
        attempts++;
        lastAttemptAt = when;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getReportId() {
        return reportId;
    }

    public String getRecipient() {
        return recipient;
    }

    public DeliveryStatus getStatus() {
        return status;
    }

    public void setStatus(DeliveryStatus status) {
        this.status = status;
    }

    public int getAttempts() {
        return attempts;
    }

    public void setAttempts(int attempts) {
        this.attempts = attempts;
    }

    public LocalDateTime getLastAttemptAt() {
        return lastAttemptAt;
    }

    public void setLastAttemptAt(LocalDateTime lastAttemptAt) {
        this.lastAttemptAt = lastAttemptAt;
    }

    public String getLastError() {
        return lastError;
    }

    public void setLastError(String lastError) {
        this.lastError = lastError;
    }
}
