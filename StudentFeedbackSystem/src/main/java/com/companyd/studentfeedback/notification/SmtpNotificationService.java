package com.companyd.studentfeedback.notification;

import com.companyd.studentfeedback.config.AppProperties;
import com.companyd.studentfeedback.exception.EmailDeliveryException;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.springframework.core.io.FileSystemResource;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import java.nio.file.Path;

/**
 * Sends email through SMTP using Spring Mail (Jakarta Mail). SMTP host and
 * credentials come from configuration (Mailtrap sandbox during development).
 */
@Service
public class SmtpNotificationService implements NotificationService {

    private final JavaMailSender mailSender;
    private final AppProperties props;

    /**
     * Creates the service.
     *
     * @param mailSender Spring mail sender configured from {@code spring.mail.*}
     * @param props      application settings (sender address)
     */
    public SmtpNotificationService(JavaMailSender mailSender, AppProperties props) {
        this.mailSender = mailSender;
        this.props = props;
    }

    @Override
    public void send(String to, String subject, String body, Path attachment) throws EmailDeliveryException {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, attachment != null, "UTF-8");
            helper.setFrom(props.mailFrom());
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(body, false);
            if (attachment != null) {
                helper.addAttachment(attachment.getFileName().toString(), new FileSystemResource(attachment));
            }
            mailSender.send(message);
        } catch (MessagingException | MailException e) {
            throw new EmailDeliveryException("Email to " + to + " failed: " + e.getMessage(), e);
        }
    }
}
