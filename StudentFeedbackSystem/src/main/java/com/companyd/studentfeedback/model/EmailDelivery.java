package com.companyd.studentfeedback.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

/** Delivery record of an approved report's email (FR22). Contains staff data only. */
@Entity
@Table(name = "email_deliveries")
public class EmailDelivery {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.EAGER)
    @JoinColumn(name = "report_id")
    private Report report;

    @Column(nullable = false, length = 120)
    private String recipient;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private DeliveryStatus status = DeliveryStatus.RETRYING;

    @Column(nullable = false)
    private int attempts;

    @Column(name = "last_error", length = 500)
    private String lastError;

    @Column(name = "last_attempt_at")
    private LocalDateTime lastAttemptAt;

    /** Required by JPA. */
    protected EmailDelivery() {
    }

    /**
     * Creates a delivery record.
     *
     * @param report    report being sent
     * @param recipient LIC address
     */
    public EmailDelivery(Report report, String recipient) {
        this.report = report;
        this.recipient = recipient;
    }

    /** Records a successful attempt. */
    public void recordSuccess() {
        attempts++;
        lastAttemptAt = LocalDateTime.now();
        status = DeliveryStatus.SENT;
        lastError = null;
    }

    /**
     * Records a failed attempt.
     *
     * @param error   error message
     * @param isFinal true when no attempts remain
     */
    public void recordFailure(String error, boolean isFinal) {
        attempts++;
        lastAttemptAt = LocalDateTime.now();
        lastError = error == null ? "Unknown error" : error.substring(0, Math.min(error.length(), 500));
        status = isFinal ? DeliveryStatus.FAILED : DeliveryStatus.RETRYING;
    }

    public Long getId() {
        return id;
    }

    public Report getReport() {
        return report;
    }

    public String getRecipient() {
        return recipient;
    }

    public DeliveryStatus getStatus() {
        return status;
    }

    public int getAttempts() {
        return attempts;
    }

    public String getLastError() {
        return lastError;
    }

    public LocalDateTime getLastAttemptAt() {
        return lastAttemptAt;
    }
}
