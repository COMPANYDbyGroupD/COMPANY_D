package com.companyd.feedback.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.companyd.feedback.exception.ReportNotApprovedException;
import com.companyd.feedback.fakes.TestWorld;
import com.companyd.feedback.model.DeliveryStatus;
import com.companyd.feedback.model.EmailDelivery;
import com.companyd.feedback.model.Report;
import com.companyd.feedback.model.ReportStatus;
import org.junit.jupiter.api.Test;

/**
 * Tests for EmailDeliveryService and the EmailSender thread (TC-EM-01 to TC-EM-04, FR20-FR22).
 * Branch: feature/d2-quality-assurance (Munasinghe)
 */
public class EmailDeliveryServiceTest {

    private Report approvedReport() {
        Report r = new Report(1);
        r.setId(7);
        r.setStatus(ReportStatus.APPROVED);
        return r;
    }

    @Test
    public void neverEmailsAnUnapprovedReport() throws Exception { // TC-EM-01
        TestWorld w = new TestWorld();
        Report r = new Report(1);
        r.setStatus(ReportStatus.PENDING_APPROVAL);
        assertThrows(ReportNotApprovedException.class,
                () -> w.email.sendReport(r, "x@test.lk", "Dr X", "EC2493 OOP", "2026 S2", true));
        assertEquals(0, w.mailer.calls);
    }

    @Test
    public void sendsApprovedReport() throws Exception { // TC-EM-02
        TestWorld w = new TestWorld();
        EmailDelivery d = w.email.sendReport(approvedReport(), "x@test.lk", "Dr X", "EC2493 OOP", "2026 S2", true);
        assertEquals(DeliveryStatus.SENT, d.getStatus());
        assertEquals(1, d.getAttempts());
        assertEquals("x@test.lk", w.mailer.sentTo.get(0));
    }

    @Test
    public void retriesThenSucceeds() throws Exception { // TC-EM-03
        TestWorld w = new TestWorld();
        w.mailer.failuresLeft = 2;
        EmailDelivery d = w.email.sendReport(approvedReport(), "x@test.lk", "Dr X", "EC2493 OOP", "2026 S2", true);
        assertEquals(DeliveryStatus.SENT, d.getStatus());
        assertEquals(3, d.getAttempts());
    }

    @Test
    public void givesUpAndAlertsTheAdministrator() throws Exception { // TC-EM-04
        TestWorld w = new TestWorld();
        w.mailer.failuresLeft = 10;
        EmailDelivery d = w.email.sendReport(approvedReport(), "x@test.lk", "Dr X", "EC2493 OOP", "2026 S2", true);
        assertEquals(DeliveryStatus.FAILED, d.getStatus());
        assertEquals(3, d.getAttempts());
        assertEquals("EMAIL_FAILED", w.alerts.open().get(0).getCategory());
    }
}
