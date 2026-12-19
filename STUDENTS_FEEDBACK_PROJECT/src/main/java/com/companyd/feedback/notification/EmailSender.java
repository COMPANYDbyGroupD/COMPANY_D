package com.companyd.feedback.notification;

import com.companyd.feedback.exception.EmailDeliveryException;
import com.companyd.feedback.model.DeliveryStatus;
import com.companyd.feedback.model.EmailDelivery;
import com.companyd.feedback.repository.DeliveryRepository;
import com.companyd.feedback.service.AlertService;
import com.companyd.feedback.service.AuditService;
import java.io.File;
import java.time.LocalDateTime;
import java.util.logging.Logger;

/**
 * Sends one report email in its own thread (implements Runnable), so the Dean does not
 * wait for the mail server. Tries again after a delay; after the last try it stores FAILED
 * and alerts the Administrator (FR21, FR22).
 * Branch: feature/d2-email-notification (Tharana)
 */
public class EmailSender implements Runnable {

    private static final Logger LOG = Logger.getLogger(EmailSender.class.getName());

    private final NotificationService mail;
    private final DeliveryRepository deliveries;
    private final AlertService alerts;
    private final AuditService audit;
    private final EmailDelivery delivery;
    private final String subject;
    private final String body;
    private final File attachment;
    private final int maxAttempts;
    private final long delayMillis;

    public EmailSender(NotificationService mail, DeliveryRepository deliveries, AlertService alerts,
                       AuditService audit, EmailDelivery delivery, String subject, String body, File attachment,
                       int maxAttempts, long delayMillis) {
        this.mail = mail;
        this.deliveries = deliveries;
        this.alerts = alerts;
        this.audit = audit;
        this.delivery = delivery;
        this.subject = subject;
        this.body = body;
        this.attachment = attachment;
        this.maxAttempts = maxAttempts;
        this.delayMillis = delayMillis;
    }

    @Override
    public void run() {
        for (int attempt = 1; attempt <= maxAttempts; attempt++) {
            delivery.recordAttempt(LocalDateTime.now());
            try {
                mail.send(delivery.getRecipient(), subject, body, attachment);
                delivery.setStatus(DeliveryStatus.SENT);
                delivery.setLastError(null);
                deliveries.save(delivery);
                audit.log("system", "REPORT", String.valueOf(delivery.getReportId()), "EMAIL_SENT", null,
                        "SENT", "Report emailed to the Lecturer in Charge");
                return;
            } catch (EmailDeliveryException e) {
                LOG.warning("Email attempt " + attempt + " failed: " + e.getMessage());
                delivery.setLastError(e.getMessage());
                if (attempt < maxAttempts) {
                    delivery.setStatus(DeliveryStatus.RETRYING);
                    deliveries.save(delivery);
                    pause();
                }
            }
        }
        delivery.setStatus(DeliveryStatus.FAILED);
        deliveries.save(delivery);
        audit.log("system", "REPORT", String.valueOf(delivery.getReportId()), "EMAIL_FAILED", null, "FAILED",
                "Gave up after " + maxAttempts + " attempts");
        alerts.raise("EMAIL_FAILED", "Report " + delivery.getReportId() + " could not be emailed to "
                + delivery.getRecipient() + " after " + maxAttempts + " attempts. Use Resend email after "
                + "checking the mail settings.");
    }

    private void pause() {
        try {
            Thread.sleep(delayMillis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
