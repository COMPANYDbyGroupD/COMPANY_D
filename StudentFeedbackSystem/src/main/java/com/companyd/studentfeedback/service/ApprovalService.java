package com.companyd.studentfeedback.service;

import com.companyd.studentfeedback.exception.ResourceNotFoundException;
import com.companyd.studentfeedback.model.Report;
import com.companyd.studentfeedback.model.User;
import com.companyd.studentfeedback.notification.ReportApprovedEvent;
import com.companyd.studentfeedback.repository.UserRepository;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Dean approval workflow (FR16 to FR18). Approval publishes a
 * {@link ReportApprovedEvent}; the email is sent by a listener only after the
 * approval has been committed, so a report is never emailed before approval.
 */
@Service
public class ApprovalService {

    private final ReportService reports;
    private final UserRepository users;
    private final AuditLogService audit;
    private final AlertService alerts;
    private final ApplicationEventPublisher events;

    /**
     * Creates the service.
     *
     * @param reports report service
     * @param users   user repository
     * @param audit   audit log
     * @param alerts  administrator alerts
     * @param events  Spring event publisher
     */
    public ApprovalService(ReportService reports, UserRepository users, AuditLogService audit, AlertService alerts,
                           ApplicationEventPublisher events) {
        this.reports = reports;
        this.users = users;
        this.audit = audit;
        this.alerts = alerts;
        this.events = events;
    }

    /**
     * Approves one report.
     *
     * @param reportId     report ID
     * @param deanUsername logged-in Dean
     * @return approved report
     */
    @Transactional
    public Report approve(Long reportId, String deanUsername) {
        Report report = reports.get(reportId);
        String old = report.getStatus().name();
        report.approve(fullName(deanUsername));
        reports.renderFiles(report);
        audit.record("REPORT", reportId, "STATUS_CHANGED", old, "APPROVED", deanUsername, "Approved by Dean");
        events.publishEvent(new ReportApprovedEvent(reportId));
        return report;
    }

    /**
     * Approves every ticked report (the Dean's checkbox list).
     *
     * @param reportIds    report IDs
     * @param deanUsername logged-in Dean
     * @return approved reports
     */
    @Transactional
    public List<Report> approveAll(List<Long> reportIds, String deanUsername) {
        if (reportIds == null || reportIds.isEmpty()) {
            throw new IllegalArgumentException("Select at least one report to approve");
        }
        return reportIds.stream().map(id -> approve(id, deanUsername)).toList();
    }

    /**
     * Rejects a report with a comment; it returns to the Administrator (FR18).
     *
     * @param reportId     report ID
     * @param deanUsername logged-in Dean
     * @param comment      reason, required
     * @return rejected report
     */
    @Transactional
    public Report reject(Long reportId, String deanUsername, String comment) {
        Report report = reports.get(reportId);
        String old = report.getStatus().name();
        report.reject(fullName(deanUsername), comment);
        audit.record("REPORT", reportId, "STATUS_CHANGED", old, "REJECTED", deanUsername, comment);
        alerts.raise("REPORT_REJECTED", "Report " + reportId + " (" + report.getSession().getModule().getCode()
                + ") was rejected: " + comment);
        return report;
    }

    /**
     * Regenerates a rejected report and resubmits it (FR18).
     *
     * @param reportId report ID
     * @param actor    Administrator username
     * @return report, PENDING_APPROVAL again
     */
    @Transactional
    public Report resubmit(Long reportId, String actor) {
        Report report = reports.get(reportId);
        return reports.generateForSession(report.getSession().getId(), actor);
    }

    private String fullName(String username) {
        return users.findByUsername(username).map(User::getFullName)
                .orElseThrow(() -> new ResourceNotFoundException("User", username));
    }
}
