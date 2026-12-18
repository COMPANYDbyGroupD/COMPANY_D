package com.companyd.studentfeedback.notification;

import com.companyd.studentfeedback.exception.EmailDeliveryException;

import java.nio.file.Path;

/**
 * Sends emails. Hidden behind an interface so tests can use a mock instead of
 * a mail server (brief FAQ).
 */
public interface NotificationService {

    /**
     * Sends an email with an optional PDF attachment.
     *
     * @param to         recipient address
     * @param subject    subject line
     * @param body       plain-text body
     * @param attachment file to attach, or null
     * @throws EmailDeliveryException if the message cannot be sent
     */
    void send(String to, String subject, String body, Path attachment) throws EmailDeliveryException;
}
