package com.companyd.feedback.notification;

import com.companyd.feedback.exception.EmailDeliveryException;
import java.io.File;

/**
 * Sends one email with an attachment. An interface, so tests can use a fake sender
 * instead of a real mail server.
 * Branch: feature/d2-email-notification (Tharana)
 */
public interface NotificationService {

    void send(String to, String subject, String body, File attachment) throws EmailDeliveryException;
}
