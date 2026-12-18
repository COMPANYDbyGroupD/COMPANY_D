package com.companyd.studentfeedback.service;

import com.companyd.studentfeedback.config.AppProperties;
import com.companyd.studentfeedback.exception.EmailDeliveryException;
import com.companyd.studentfeedback.exception.ReportNotApprovedException;
import com.companyd.studentfeedback.exception.ResourceNotFoundException;
import com.companyd.studentfeedback.model.EmailDelivery;
import com.companyd.studentfeedback.model.FeedbackSession;
import com.companyd.studentfeedback.model.Report;
import com.companyd.studentfeedback.model.ReportStatus;
import com.companyd.studentfeedback.notification.NotificationService;
import com.companyd.studentfeedback.repository.EmailDeliveryRepository;
import com.companyd.studentfeedback.repository.ReportRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.nio.file.Path;
import java.util.List;

/**
 * Emails approved reports to the LIC with configurable retries (FR20 to FR22).
 * Delivery status is stored after every attempt so the Administrator can see it.
 */
@Service
public class EmailDeliveryService {

    private static final Logger LOG = LoggerFactory.getLogger(EmailDeliveryService.class);

    private final ReportRepository reports;
    private final EmailDeliveryRepository deliveries;
    private final NotificationService notifications;
    private final AuditLogService audit;
    private final AlertService alerts;
    private final AppProperties props;

    /**
     * Creates the service.
     *
     * @param reports       report repository
     * @param deliveries    delivery repository
     * @param notifications email sender
     * @param audit         audit log
     * @param alerts        administrator alerts
     * @param props         settings (retries, delay)
     */
    public EmailDeliveryService(ReportRepository reports, EmailDeliveryRepository deliveries,
                                NotificationService notifications, AuditLogService audit, AlertService alerts,
                                AppProperties props) {
        this.reports = reports;
        this.deliveries = deliveries;
        this.notifications = notifications;
        this.audit = audit;
        this.alerts = alerts;
        this.props = props;
    }

    /**
     * Sends an approved report to its LIC, retrying on failure.
     *
     * @param reportId report ID
     * @param actor    username or SYSTEM
     * @return the delivery record (SENT or FAILED)
     * @throws ReportNotApprovedException if the report is not APPROVED
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public EmailDelivery deliver(Long reportId, String actor) {
        Report report = reports.findById(reportId).orElseThrow(() -> new ResourceNotFoundException("Report", reportId));
        if (report.getStatus() != ReportStatus.APPROVED) {
            throw new ReportNotApprovedException(reportId);
        }
        FeedbackSession s = report.getSession();
        String to = s.getLecturer().getEmail();
        EmailDelivery delivery = deliveries.save(new EmailDelivery(report, to));
        Path attachment = report.getFilePath() == null ? null : Path.of(report.getFilePath());
        int max = Math.max(1, props.mailMaxAttempts());

        for (int attempt = 1; attempt <= max; attempt++) {
            try {
                notifications.send(to, subject(s), body(report), attachment);
                delivery.recordSuccess();
                deliveries.save(delivery);
                audit.record("REPORT", reportId, "EMAIL_SENT", null, "SENT", actor, "To " + to);
                return delivery;
            } catch (EmailDeliveryException e) {
                boolean last = attempt == max;
                delivery.recordFailure(e.getMessage(), last);
                deliveries.save(delivery);
                LOG.warn("Email attempt {}/{} for report {} failed: {}", attempt, max, reportId, e.getMessage());
                if (last) {
                    audit.record("REPORT", reportId, "EMAIL_FAILED", null, "FAILED", actor, e.getMessage());
                    alerts.raise("EMAIL_FAILED", "Report " + reportId + " could not be emailed to " + to
                            + " after " + max + " attempts. Use Retry on the Reports page.");
                } else {
                    pause();
                }
            }
        }
        return delivery;
    }

    /**
     * All delivery records, newest first.
     *
     * @return deliveries
     */
    @Transactional(readOnly = true)
    public List<EmailDelivery> all() {
        return deliveries.findAllByOrderByIdDesc();
    }

    /**
     * Subject line, e.g. "Approved student feedback report: EC2493 Object Oriented Programming (2026 S2)".
     *
     * @param s session
     * @return subject
     */
    static String subject(FeedbackSession s) {
        return "Approved student feedback report: " + s.getModule().getCode() + " " + s.getModule().getName()
                + " (" + s.getSemester().getName() + ")";
    }

    /**
     * Professional plain-text body.
     *
     * @param r report
     * @return body
     */
    static String body(Report r) {
        FeedbackSession s = r.getSession();
        return "Dear " + s.getLecturer().getFullName() + ",\n\n"
                + "Please find attached the student feedback report for " + s.getModule().getCode() + " "
                + s.getModule().getName() + ", " + s.getSemester().getName() + ".\n\n"
                + "Responses: " + r.getResponseCount() + " of " + s.getEnrolment() + " enrolled students\n"
                + "Overall score: " + (r.getOverallScore() == null ? "-" : r.getOverallScore()) + " out of 5\n"
                + "Approved by: " + r.getDecidedBy() + " on " + r.getDecisionDate() + "\n\n"
                + "All responses were collected anonymously. Please treat the comments in the appendix as "
                + "confidential.\n\n"
                + "Kind regards,\nFaculty of Engineering, SLIIT\n(This message was sent automatically by the Student "
                + "Feedback System.)";
    }

    private void pause() {
        try {
            Thread.sleep(Math.max(0, props.mailRetryDelayMs()));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
