package com.companyd.feedback.notification;

import com.companyd.feedback.exception.EmailDeliveryException;
import jakarta.mail.Authenticator;
import jakarta.mail.Message;
import jakarta.mail.MessagingException;
import jakarta.mail.PasswordAuthentication;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeBodyPart;
import jakarta.mail.internet.MimeMessage;
import jakarta.mail.internet.MimeMultipart;
import java.io.File;
import java.io.IOException;
import java.util.Properties;

/**
 * Sends email through an SMTP server with Jakarta Mail (FR20).
 * Use Mailtrap or a local fake SMTP server while testing. Settings come from config.properties.
 * Branch: feature/d2-email-notification (Tharana)
 */
public class SmtpNotificationService implements NotificationService {

    private final Session mailSession;
    private final String from;

    public SmtpNotificationService(String host, int port, final String username, final String password,
                                   boolean auth, boolean startTls, String from) {
        Properties props = new Properties();
        props.put("mail.smtp.host", host);
        props.put("mail.smtp.port", String.valueOf(port));
        props.put("mail.smtp.auth", String.valueOf(auth));
        props.put("mail.smtp.starttls.enable", String.valueOf(startTls));
        props.put("mail.smtp.connectiontimeout", "5000");
        props.put("mail.smtp.timeout", "5000");
        if (auth) {
            // Anonymous inner class that gives the user name and password to the server.
            this.mailSession = Session.getInstance(props, new Authenticator() {
                @Override
                protected PasswordAuthentication getPasswordAuthentication() {
                    return new PasswordAuthentication(username, password);
                }
            });
        } else {
            this.mailSession = Session.getInstance(props);
        }
        this.from = from;
    }

    @Override
    public void send(String to, String subject, String body, File attachment) throws EmailDeliveryException {
        try {
            MimeMessage message = new MimeMessage(mailSession);
            message.setFrom(new InternetAddress(from));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(to));
            message.setSubject(subject);

            MimeBodyPart text = new MimeBodyPart();
            text.setText(body, "UTF-8");
            MimeMultipart parts = new MimeMultipart();
            parts.addBodyPart(text);
            if (attachment != null) {
                MimeBodyPart file = new MimeBodyPart();
                file.attachFile(attachment);
                parts.addBodyPart(file);
            }
            message.setContent(parts);
            Transport.send(message);
        } catch (MessagingException | IOException e) {
            throw new EmailDeliveryException("Could not send email to " + to + ": " + e.getMessage(), e);
        }
    }
}
