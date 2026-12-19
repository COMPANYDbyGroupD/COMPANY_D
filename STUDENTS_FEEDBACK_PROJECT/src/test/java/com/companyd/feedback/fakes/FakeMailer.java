package com.companyd.feedback.fakes;

import com.companyd.feedback.exception.EmailDeliveryException;
import com.companyd.feedback.notification.NotificationService;
import java.io.File;
import java.util.ArrayList;

/** Pretends to send email. Can be told to fail the first few times. */
public class FakeMailer implements NotificationService {

    public int failuresLeft = 0;
    public int calls = 0;
    public final ArrayList<String> sentTo = new ArrayList<String>();
    public final ArrayList<String> subjects = new ArrayList<String>();

    @Override
    public synchronized void send(String to, String subject, String body, File attachment)
            throws EmailDeliveryException {
        calls++;
        if (failuresLeft > 0) {
            failuresLeft--;
            throw new EmailDeliveryException("SMTP server not reachable", null);
        }
        sentTo.add(to);
        subjects.add(subject);
    }
}
