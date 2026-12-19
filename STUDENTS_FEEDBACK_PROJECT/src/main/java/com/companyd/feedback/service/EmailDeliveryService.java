package com.companyd.feedback.service;

import com.companyd.feedback.exception.ReportNotApprovedException;
import com.companyd.feedback.model.EmailDelivery;
import com.companyd.feedback.model.Report;
import com.companyd.feedback.model.ReportStatus;
import com.companyd.feedback.notification.EmailSender;
import com.companyd.feedback.notification.NotificationService;
import com.companyd.feedback.repository.DeliveryRepository;
import java.io.File;
import java.util.ArrayList;

/**
 * Emails approved reports to the Lecturer in Charge (FR20-FR22).
 * A report that is not APPROVED is never emailed.
 * Branch: feature/d2-email-notification (Tharana)
 */
public class EmailDeliveryService {

    private final NotificationService mail;
    private final DeliveryRepository deliveries;
    private final AlertService alerts;
    private final AuditService audit;
    private final int maxAttempts;
    private final long retryDelayMillis;

    public EmailDeliveryService(NotificationService mail, DeliveryRepository deliveries, AlertService alerts,
                                AuditService audit, int maxAttempts, long retryDelayMillis) {
        this.mail = mail;
        this.deliveries = deliveries;
        this.alerts = alerts;
        this.audit = audit;
        this.maxAttempts = maxAttempts;
        this.retryDelayMillis = retryDelayMillis;
    }

    /**
     * Starts sending in a new thread.
     * @param waitForResult true to wait until the thread finishes (used by "Resend email" and tests)
     * @return the delivery record (its status is final only when waitForResult is true)
     * @throws ReportNotApprovedException if the report is not approved
     */
    public EmailDelivery sendReport(Report report, String recipient, String lecturerName, String moduleText,
                                    String semesterName, boolean waitForResult) throws ReportNotApprovedException {
        if (report.getStatus() != ReportStatus.APPROVED) {
            throw new ReportNotApprovedException("Report " + report.getId() + " is " + report.getStatus()
                    + ". Only approved reports can be emailed.");
        }
        EmailDelivery delivery = new EmailDelivery(report.getId(), recipient);
        deliveries.save(delivery);

        String subject = "Student feedback report: " + moduleText + " (" + semesterName + ")";
        String body = "Dear " + lecturerName + ",\n\n"
                + "Please find attached the anonymous student feedback report for " + moduleText + ", "
                + semesterName + ". The report has been reviewed and approved by the Dean.\n\n"
                + "Responses: " + report.getResponseCount() + "\n"
                + "Overall score: " + report.getOverallScore() + " / 5\n\n"
                + "The comments are shown exactly as students wrote them and cannot be traced to any student.\n\n"
                + "Kind regards,\nFaculty Administration\nSLIIT Faculty of Engineering";
        File pdf = report.getPdfPath() == null ? null : new File(report.getPdfPath());

        EmailSender sender = new EmailSender(mail, deliveries, alerts, audit, delivery, subject, body, pdf,
                maxAttempts, retryDelayMillis);
        Thread thread = new Thread(sender, "email-report-" + report.getId());
        thread.start();
        if (waitForResult) {
            try {
                thread.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
        return delivery;
    }

    public ArrayList<EmailDelivery> all() {
        return deliveries.findAll();
    }
}
