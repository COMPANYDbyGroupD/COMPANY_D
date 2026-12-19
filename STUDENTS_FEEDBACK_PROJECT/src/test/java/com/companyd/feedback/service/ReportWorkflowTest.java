package com.companyd.feedback.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.companyd.feedback.exception.DuplicateRecordException;
import com.companyd.feedback.exception.InsufficientResponsesException;
import com.companyd.feedback.exception.InvalidStatusTransitionException;
import com.companyd.feedback.exception.ValidationException;
import com.companyd.feedback.fakes.TestWorld;
import com.companyd.feedback.model.AuditEntry;
import com.companyd.feedback.model.Report;
import com.companyd.feedback.model.ReportStatus;
import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import org.junit.jupiter.api.Test;

/**
 * Report generation and the Dean's approval workflow (TC-WF-01 to TC-WF-07, FR14-FR21).
 * Branch: feature/d2-quality-assurance (Munasinghe)
 */
public class ReportWorkflowTest {

    private ArrayList<Long> ids(long... values) {
        ArrayList<Long> list = new ArrayList<Long>();
        for (long v : values) {
            list.add(v);
        }
        return list;
    }

    @Test
    public void closingMakesAPendingReport() throws Exception { // TC-WF-01
        TestWorld w = new TestWorld();
        w.submitResponses(8);
        String message = w.sessions.close(w.session.getId(), "admin");
        assertTrue(message.contains("sent to the Dean"));
        Report r = w.reports.findForSession(w.session.getId());
        assertEquals(ReportStatus.PENDING_APPROVAL, r.getStatus());
        assertEquals(8, r.getResponseCount());
        assertTrue(new File(r.getPdfPath()).getName().startsWith("2026S2_EC2493_Perera_S"));
    }

    @Test
    public void tooFewResponsesMeansNoReportAndAnAlert() throws Exception { // TC-WF-02 (FR15)
        TestWorld w = new TestWorld();
        w.submitResponses(3);
        String message = w.sessions.close(w.session.getId(), "admin");
        assertTrue(message.contains("No report was made"));
        assertNull(w.reports.findForSession(w.session.getId()));
        assertEquals("TOO_FEW_RESPONSES", w.alerts.open().get(0).getCategory());
        assertThrows(InsufficientResponsesException.class,
                () -> w.reports.generateForSession(w.session.getId(), "admin"));
    }

    @Test
    public void approvalEmailsTheLecturer() throws Exception { // TC-WF-03 (FR17, FR20)
        TestWorld w = new TestWorld();
        w.submitResponses(6);
        w.sessions.close(w.session.getId(), "admin");
        Report r = w.reports.findForSession(w.session.getId());
        w.approvals.approve(ids(r.getId()), w.dean);
        assertEquals(ReportStatus.APPROVED, r.getStatus());
        assertEquals("Prof. Test Dean", r.getDecidedBy());
        assertEquals("Prof. Test Dean", w.generator.lastData.getApprovedBy()); // cover page shows approval
        waitForEmail(w);
        assertEquals("nimal@test.lk", w.mailer.sentTo.get(0));
        assertEquals(1, w.approvals.approvedFor(w.lecturerId).size());
    }

    @Test
    public void rejectNeedsCommentAndGoesBackToAdmin() throws Exception { // TC-WF-04 (FR17, FR18)
        TestWorld w = new TestWorld();
        w.submitResponses(6);
        w.sessions.close(w.session.getId(), "admin");
        Report r = w.reports.findForSession(w.session.getId());
        assertThrows(ValidationException.class, () -> w.approvals.reject(r.getId(), " ", w.dean));
        w.approvals.reject(r.getId(), "Please check section C", w.dean);
        assertEquals(ReportStatus.REJECTED, r.getStatus());
        assertEquals("REPORT_REJECTED", w.alerts.open().get(0).getCategory());
        assertEquals(0, w.mailer.calls);

        w.reports.resubmit(r.getId(), "admin");
        assertEquals(ReportStatus.PENDING_APPROVAL, r.getStatus());
        assertNull(r.getDecidedBy());
    }

    @Test
    public void cannotApproveTwiceOrApproveARejectedReport() throws Exception { // TC-WF-05
        TestWorld w = new TestWorld();
        w.submitResponses(6);
        w.sessions.close(w.session.getId(), "admin");
        Report r = w.reports.findForSession(w.session.getId());
        w.approvals.reject(r.getId(), "Not yet", w.dean);
        assertThrows(InvalidStatusTransitionException.class, () -> w.approvals.approve(ids(r.getId()), w.dean));
        assertThrows(DuplicateRecordException.class, () -> w.reports.generateForSession(w.session.getId(), "a"));
    }

    @Test
    public void everyStatusChangeIsAudited() throws Exception { // TC-WF-06 (FR19)
        TestWorld w = new TestWorld();
        w.submitResponses(6);
        w.sessions.close(w.session.getId(), "admin");
        Report r = w.reports.findForSession(w.session.getId());
        w.approvals.approve(ids(r.getId()), w.dean);
        ArrayList<String> changes = new ArrayList<String>();
        for (AuditEntry e : w.audit.recent(100)) {
            if ("REPORT".equals(e.getEntityType()) && "STATUS_CHANGED".equals(e.getAction())) {
                changes.add(e.getOldValue() + ">" + e.getNewValue());
            }
        }
        assertTrue(changes.containsAll(Arrays.asList("DRAFT>PENDING_APPROVAL", "PENDING_APPROVAL>APPROVED")));
        for (AuditEntry e : w.audit.recent(100)) {
            assertTrue(e.getDetails() == null || !e.getDetails().contains("Clear and helpful lectures")); // no student comments
        }
    }

    @Test
    public void resendWaitsForTheResult() throws Exception { // TC-WF-07 (FR22)
        TestWorld w = new TestWorld();
        w.submitResponses(6);
        w.sessions.close(w.session.getId(), "admin");
        Report r = w.reports.findForSession(w.session.getId());
        w.approvals.approve(ids(r.getId()), w.dean);
        waitForEmail(w);
        assertNotNull(w.approvals.resend(r.getId(), "admin"));
        assertEquals(2, w.mailer.sentTo.size());
    }

    /** Approval sends the email in another thread, so wait a little for it. */
    private void waitForEmail(TestWorld w) throws InterruptedException {
        for (int i = 0; i < 50 && w.mailer.sentTo.isEmpty(); i++) {
            Thread.sleep(20);
        }
    }
}
