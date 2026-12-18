package com.companyd.studentfeedback.integration;

import com.companyd.studentfeedback.model.Report;
import com.companyd.studentfeedback.model.ReportStatus;
import com.companyd.studentfeedback.notification.NotificationService;
import com.companyd.studentfeedback.repository.ResponseRepository;
import com.companyd.studentfeedback.service.ApprovalService;
import com.companyd.studentfeedback.service.ReportService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * TC-IT-04: loads database/sample-data.sql (30 anonymous EC2493 responses),
 * closes the session, approves the report and copies the final PDF/HTML to
 * target/sample-report for submission (brief deliverables 8 and 14.2).
 */
@SpringBootTest
@ActiveProfiles("test")
@TestPropertySource(properties = {
    "spring.datasource.url=jdbc:h2:mem:sampletest;MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1",
    "spring.jpa.defer-datasource-initialization=true",
    "spring.sql.init.mode=always",
    "spring.sql.init.data-locations=classpath:db/sample-data.sql",
    "app.report-dir=target/sample-report"
})
class SampleDataReportTest {

    @Autowired
    private JdbcTemplate jdbc;
    @Autowired
    private ResponseRepository responses;
    @Autowired
    private ReportService reports;
    @Autowired
    private ApprovalService approvals;

    @MockitoBean
    private NotificationService notifications;

    @Test
    @DisplayName("TC-IT-04 sample script loads 30 anonymous responses and produces an approved PDF report")
    void sampleReport() throws Exception {
        assertThat(responses.countBySessionId(1001L)).isEqualTo(30);
        assertThat(jdbc.queryForObject("select count(*) from access_codes where session_id = 1001 and used = true",
                Integer.class)).isEqualTo(30);

        Report report = reports.closeAndReport(1001L, "admin").orElseThrow();
        assertThat(report.getStatus()).isEqualTo(ReportStatus.PENDING_APPROVAL);
        assertThat(report.getResponseCount()).isEqualTo(30);
        assertThat(report.getOverallScore()).isBetween(3.0, 4.8);

        Report approved = approvals.approve(report.getId(), "dean");
        assertThat(approved.getDecidedBy()).isEqualTo("Prof. Ruwan Jayasekara");
        Path pdf = Path.of(approved.getFilePath());
        assertThat(pdf.getFileName().toString()).isEqualTo("2026S2_EC2493_Perera_S1001.pdf");
        assertThat(Files.size(pdf)).isGreaterThan(30_000);
        assertThat(new String(Files.readAllBytes(pdf), 0, 5)).isEqualTo("%PDF-");

        Path out = Path.of("target", "sample-report", "Sample_Report_EC2493.pdf");
        Files.copy(pdf, out, StandardCopyOption.REPLACE_EXISTING);

        // Session 1002 has only 3 responses: below the threshold, no report (FR15)
        assertThat(reports.closeAndReport(1002L, "admin")).isEmpty();
    }
}
