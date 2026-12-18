package com.companyd.studentfeedback.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

/** A notice shown on the Administrator dashboard, e.g. too few responses (FR15) or email failure (FR21). */
@Entity
@Table(name = "admin_alerts")
public class AdminAlert {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 60)
    private String category;

    @Column(nullable = false, length = 500)
    private String message;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private boolean acknowledged;

    /** Required by JPA. */
    protected AdminAlert() {
    }

    /**
     * Creates an alert.
     *
     * @param category short category, e.g. LOW_RESPONSES
     * @param message  text for the administrator
     */
    public AdminAlert(String category, String message) {
        this.category = category;
        this.message = message;
        this.createdAt = LocalDateTime.now();
    }

    /** Marks the alert as read. */
    public void acknowledge() {
        this.acknowledged = true;
    }

    public Long getId() {
        return id;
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
}
