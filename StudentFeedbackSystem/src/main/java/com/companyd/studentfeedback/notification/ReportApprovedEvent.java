package com.companyd.studentfeedback.notification;

/**
 * Observer pattern: published when the Dean approves a report. The email
 * listener reacts to it, so approval code knows nothing about email (FR20).
 *
 * @param reportId the approved report
 */
public record ReportApprovedEvent(Long reportId) {
}
