package com.companyd.studentfeedback.service;

import com.companyd.studentfeedback.TestData;
import com.companyd.studentfeedback.config.AppProperties;
import com.companyd.studentfeedback.exception.EmailDeliveryException;
import com.companyd.studentfeedback.exception.ReportNotApprovedException;
import com.companyd.studentfeedback.model.DeliveryStatus;
import com.companyd.studentfeedback.model.EmailDelivery;
import com.companyd.studentfeedback.model.Report;
import com.companyd.studentfeedback.model.ReportStatus;
import com.companyd.studentfeedback.notification.NotificationService;
import com.companyd.studentfeedback.repository.EmailDeliveryRepository;
import com.companyd.studentfeedback.repository.ReportRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** TC-EM-01 to TC-EM-04: email delivery with retries (FR20 to FR22). Uses a mock NotificationService. */
@ExtendWith(MockitoExtension.class)
class EmailDeliveryServiceTest {

    @Mock
    private ReportRepository reports;
    @Mock
    private EmailDeliveryRepository deliveries;
    @Mock
    private NotificationService notifications;
    @Mock
    private AuditLogService audit;
    @Mock
    private AlertService alerts;

    private EmailDeliveryService service;
    private Report report;

    @BeforeEach
    void setUp() {
        AppProperties props = new AppProperties("target/r", 5, "from@x.lk", 3, 0L, "admin@x.lk", "http://x", "Faculty");
        service = new EmailDeliveryService(reports, deliveries, notifications, audit, alerts, props);
        report = TestData.withId(new Report(TestData.session(1L, List.of(TestData.rating(1, "A", 1)),
                LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 2))), 50L);
        report.changeStatus(ReportStatus.PENDING_APPROVAL);
        when(reports.findById(50L)).thenReturn(Optional.of(report));
    }

    @Test
    @DisplayName("TC-EM-01 a report that is not APPROVED is never emailed")
    void notApproved() throws Exception {
        assertThatThrownBy(() -> service.deliver(50L, "SYSTEM")).isInstanceOf(ReportNotApprovedException.class);
        verify(notifications, never()).send(any(), any(), any(), any());
    }

    @Test
    @DisplayName("TC-EM-02 approved report is sent to the LIC with a professional subject; status SENT")
    void sent() throws Exception {
        report.approve("Prof. Dean");
        when(deliveries.save(any(EmailDelivery.class))).thenAnswer(i -> i.getArgument(0));
        doNothing().when(notifications).send(anyString(), anyString(), anyString(), any());
        EmailDelivery d = service.deliver(50L, "SYSTEM");
        assertThat(d.getStatus()).isEqualTo(DeliveryStatus.SENT);
        assertThat(d.getAttempts()).isEqualTo(1);
        verify(notifications).send(eq("lic@test.lk"), contains("Approved student feedback report: EC2493"),
                contains("Dear Dr. Test Perera"), any());
    }

    @Test
    @DisplayName("TC-EM-03 a failure is retried, then succeeds")
    void retryThenSuccess() throws Exception {
        report.approve("Prof. Dean");
        when(deliveries.save(any(EmailDelivery.class))).thenAnswer(i -> i.getArgument(0));
        doThrow(new EmailDeliveryException("timeout", null)).doNothing()
                .when(notifications).send(anyString(), anyString(), anyString(), any());
        EmailDelivery d = service.deliver(50L, "SYSTEM");
        assertThat(d.getStatus()).isEqualTo(DeliveryStatus.SENT);
        assertThat(d.getAttempts()).isEqualTo(2);
        verify(alerts, never()).raise(anyString(), anyString());
    }

    @Test
    @DisplayName("TC-EM-04 after all attempts fail: FAILED, logged and Administrator alerted (FR21)")
    void allFail() throws Exception {
        report.approve("Prof. Dean");
        when(deliveries.save(any(EmailDelivery.class))).thenAnswer(i -> i.getArgument(0));
        doThrow(new EmailDeliveryException("SMTP down", null))
                .when(notifications).send(anyString(), anyString(), anyString(), any());
        EmailDelivery d = service.deliver(50L, "SYSTEM");
        assertThat(d.getStatus()).isEqualTo(DeliveryStatus.FAILED);
        assertThat(d.getAttempts()).isEqualTo(3);
        verify(notifications, times(3)).send(anyString(), anyString(), anyString(), any());
        verify(alerts).raise(eq("EMAIL_FAILED"), contains("after 3 attempts"));
        verify(audit).record(eq("REPORT"), eq(50L), eq("EMAIL_FAILED"), any(), eq("FAILED"), eq("SYSTEM"), anyString());
    }
}
