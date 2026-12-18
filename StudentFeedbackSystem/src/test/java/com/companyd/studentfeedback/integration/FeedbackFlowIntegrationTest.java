package com.companyd.studentfeedback.integration;

import com.companyd.studentfeedback.config.DataInitializer;
import com.companyd.studentfeedback.model.Administrator;
import com.companyd.studentfeedback.model.Dean;
import com.companyd.studentfeedback.model.DeliveryStatus;
import com.companyd.studentfeedback.model.Question;
import com.companyd.studentfeedback.model.ReportStatus;
import com.companyd.studentfeedback.notification.NotificationService;
import com.companyd.studentfeedback.repository.AccessCodeRepository;
import com.companyd.studentfeedback.repository.AuditLogRepository;
import com.companyd.studentfeedback.repository.EmailDeliveryRepository;
import com.companyd.studentfeedback.repository.QuestionRepository;
import com.companyd.studentfeedback.repository.ReportRepository;
import com.companyd.studentfeedback.repository.ResponseRepository;
import com.companyd.studentfeedback.repository.UserRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * TC-IT-01: the complete flow from creating a session to the emailed report
 * (brief deliverable 7), through the real REST API, database and PDF generator.
 * Only the SMTP sender is mocked.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class FeedbackFlowIntegrationTest {

    @Autowired
    private MockMvc mvc;
    @Autowired
    private ObjectMapper json;
    @Autowired
    private UserRepository users;
    @Autowired
    private QuestionRepository questions;
    @Autowired
    private ResponseRepository responses;
    @Autowired
    private AccessCodeRepository accessCodes;
    @Autowired
    private ReportRepository reports;
    @Autowired
    private EmailDeliveryRepository deliveries;
    @Autowired
    private AuditLogRepository audit;
    @Autowired
    private PasswordEncoder encoder;
    @Autowired
    private JdbcTemplate jdbc;

    @MockitoBean
    private NotificationService notifications;

    private List<Question> savedQuestions;

    @BeforeEach
    void seed() {
        Administrator admin = new Administrator("admin", "Faculty Administrator", "admin@eng.sliit.lk");
        admin.setPasswordHash(encoder.encode("Admin@2026"));
        Dean dean = new Dean("dean", "Prof. Ruwan Jayasekara", "dean@eng.sliit.lk");
        dean.setPasswordHash(encoder.encode("Dean@2026"));
        users.saveAll(List.of(admin, dean));
        savedQuestions = questions.saveAll(DataInitializer.standardQuestions());
    }

    private JsonNode call(org.springframework.test.web.servlet.RequestBuilder rb, int expected) throws Exception {
        String body = mvc.perform(rb).andExpect(status().is(expected)).andReturn().getResponse().getContentAsString();
        return body.isEmpty() ? null : json.readTree(body);
    }

    private String body(Object o) throws Exception {
        return json.writeValueAsString(o);
    }

    private List<Map<String, Object>> answers(int base) {
        List<Map<String, Object>> list = new ArrayList<>();
        for (Question q : savedQuestions) {
            Map<String, Object> a = new java.util.HashMap<>();
            a.put("questionId", q.getId());
            switch (q.getType()) {
                case RATING -> a.put("rating", Math.max(1, Math.min(5, base + (int) (q.getId() % 2))));
                case MULTIPLE_CHOICE -> a.put("option", q.getPrompt().startsWith("Did") ? "Yes"
                        : q.getPrompt().startsWith("The workload") ? "About right" : "Mostly");
                case TEXT -> a.put("text", base >= 4 ? "Clear and helpful lectures" : "Feedback was late");
            }
            list.add(a);
        }
        return list;
    }

    @Test
    @DisplayName("TC-IT-01 session -> codes -> 6 anonymous submissions -> close -> report -> Dean approves -> email SENT")
    void fullFlow() throws Exception {
        var admin = user("admin").roles("ADMIN");
        var dean = user("dean").roles("DEAN");
        LocalDate today = LocalDate.now(java.time.ZoneId.of("Asia/Colombo"));

        // Administrator sets up module, LIC, semester and session (FR7)
        call(post("/api/admin/modules").with(admin).with(csrf()).contentType(MediaType.APPLICATION_JSON)
                .content(body(Map.of("code", "EC2493", "name", "Object Oriented Programming", "level", 2))), 201);
        JsonNode lic = call(post("/api/admin/lecturers").with(admin).with(csrf()).contentType(MediaType.APPLICATION_JSON)
                .content(body(Map.of("username", "lic.perera", "fullName", "Dr. Nimal Perera",
                        "email", "nimal.perera@eng.sliit.lk", "department", "ECE", "password", "Lic@2026"))), 201);
        JsonNode sem = call(post("/api/admin/semesters").with(admin).with(csrf()).contentType(MediaType.APPLICATION_JSON)
                .content(body(Map.of("name", "2026 S2", "startDate", "2026-07-13", "endDate", "2026-12-31"))), 201);
        JsonNode session = call(post("/api/admin/sessions").with(admin).with(csrf()).contentType(MediaType.APPLICATION_JSON)
                .content(body(Map.of("moduleCode", "EC2493", "lecturerId", lic.get("id").asLong(),
                        "semesterId", sem.get("id").asLong(), "openDate", today.minusDays(1).toString(),
                        "closeDate", today.plusDays(5).toString(), "enrolment", 30, "questionIds", List.of()))), 201);
        long sessionId = session.get("id").asLong();
        String token = session.get("link").asText().replaceAll(".*s=", "");
        assertThat(session.get("questionIds")).hasSize(16);

        // Single-use codes (FR9)
        JsonNode codes = call(post("/api/admin/sessions/" + sessionId + "/codes").with(admin).with(csrf())
                .contentType(MediaType.APPLICATION_JSON).content(body(Map.of("count", 30))), 200);
        assertThat(codes.get("codes")).hasSize(30);
        mvc.perform(get("/api/admin/sessions/" + sessionId + "/qr.png").with(admin))
                .andExpect(status().isOk());

        // Students open the form without logging in (FR2)
        mvc.perform(get("/api/feedback/sessions/" + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.moduleCode").value("EC2493"))
                .andExpect(jsonPath("$.open").value(true))
                .andExpect(jsonPath("$.questions.length()").value(16));

        // Six students submit (threshold is 5)
        for (int i = 0; i < 6; i++) {
            call(post("/api/feedback/sessions/" + token).contentType(MediaType.APPLICATION_JSON)
                    .content(body(Map.of("accessCode", codes.get("codes").get(i).asText(), "answers", answers(3 + i % 3)))),
                    200);
        }
        // Reusing a code is refused (FR5)
        call(post("/api/feedback/sessions/" + token).contentType(MediaType.APPLICATION_JSON)
                .content(body(Map.of("accessCode", codes.get("codes").get(0).asText(), "answers", answers(4)))), 409);
        // Missing mandatory answers are refused and do not use the code (FR4)
        JsonNode invalid = call(post("/api/feedback/sessions/" + token).contentType(MediaType.APPLICATION_JSON)
                .content(body(Map.of("accessCode", codes.get("codes").get(10).asText(), "answers", List.of()))), 400);
        assertThat(invalid.get("fieldErrors").size()).isGreaterThan(0);
        assertThat(accessCodes.countBySessionIdAndUsedTrue(sessionId)).isEqualTo(6);
        assertThat(responses.countBySessionId(sessionId)).isEqualTo(6);

        // Anonymity: the responses table has no column that could hold a code, time, IP or user
        List<String> cols = jdbc.queryForList(
                "select column_name from information_schema.columns where table_name = 'responses'", String.class);
        assertThat(cols).containsExactlyInAnyOrder("id", "session_id", "submitted_date");

        // Administrator closes the session -> report generated, PENDING_APPROVAL (FR11-FR16)
        JsonNode report = call(post("/api/admin/sessions/" + sessionId + "/close").with(admin).with(csrf()), 200);
        long reportId = report.get("id").asLong();
        assertThat(report.get("status").asText()).isEqualTo("PENDING_APPROVAL");
        assertThat(report.get("fileName").asText()).isEqualTo("2026S2_EC2493_Perera_S" + sessionId + ".pdf");
        Path pdf = Path.of(reports.findById(reportId).orElseThrow().getFilePath());
        assertThat(Files.size(pdf)).isGreaterThan(10_000);
        assertThat(Files.readString(pdf.resolveSibling(pdf.getFileName().toString().replace(".pdf", ".html"))))
                .contains("Executive summary", "Methodology note");

        // Students can no longer submit
        call(post("/api/feedback/sessions/" + token).contentType(MediaType.APPLICATION_JSON)
                .content(body(Map.of("accessCode", codes.get("codes").get(20).asText(), "answers", answers(4)))), 403);

        // Dean sees it and approves it (FR17) -> email sent automatically (FR20)
        mvc.perform(get("/api/dean/reports").with(dean)).andExpect(jsonPath("$[0].id").value(reportId));
        call(post("/api/dean/reports/approve").with(dean).with(csrf()).contentType(MediaType.APPLICATION_JSON)
                .content(body(Map.of("reportIds", List.of(reportId)))), 200);
        assertThat(reports.findById(reportId).orElseThrow().getStatus()).isEqualTo(ReportStatus.APPROVED);
        verify(notifications).send(eq("nimal.perera@eng.sliit.lk"), anyString(), anyString(), any());
        assertThat(deliveries.findByReportId(reportId)).singleElement()
                .satisfies(d -> assertThat(d.getStatus()).isEqualTo(DeliveryStatus.SENT));

        // Audit trail of every status change (FR19)
        assertThat(audit.findByEntityTypeAndEntityIdOrderByIdAsc("REPORT", String.valueOf(reportId)))
                .extracting(a -> a.getAction() + ":" + a.getNewValue())
                .contains("STATUS_CHANGED:DRAFT", "STATUS_CHANGED:PENDING_APPROVAL", "STATUS_CHANGED:APPROVED",
                        "EMAIL_SENT:SENT");

        // The LIC can log in and see only their approved report (FR23)
        mvc.perform(get("/api/lic/reports").with(user("lic.perera").roles("LIC")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(reportId));
    }

    @Test
    @DisplayName("TC-IT-02 below the minimum responses no report is produced and the Administrator is alerted (FR15)")
    void belowThreshold() throws Exception {
        var admin = user("admin").roles("ADMIN");
        LocalDate today = LocalDate.now(java.time.ZoneId.of("Asia/Colombo"));
        call(post("/api/admin/modules").with(admin).with(csrf()).contentType(MediaType.APPLICATION_JSON)
                .content(body(Map.of("code", "EC2410", "name", "Data Structures", "level", 2))), 201);
        JsonNode lic = call(post("/api/admin/lecturers").with(admin).with(csrf()).contentType(MediaType.APPLICATION_JSON)
                .content(body(Map.of("username", "lic.silva", "fullName", "Dr. Kamala Silva",
                        "email", "kamala@eng.sliit.lk"))), 201);
        JsonNode sem = call(post("/api/admin/semesters").with(admin).with(csrf()).contentType(MediaType.APPLICATION_JSON)
                .content(body(Map.of("name", "2026 S2", "startDate", "2026-07-13", "endDate", "2026-12-31"))), 201);
        JsonNode session = call(post("/api/admin/sessions").with(admin).with(csrf()).contentType(MediaType.APPLICATION_JSON)
                .content(body(Map.of("moduleCode", "EC2410", "lecturerId", lic.get("id").asLong(),
                        "semesterId", sem.get("id").asLong(), "openDate", today.toString(),
                        "closeDate", today.plusDays(3).toString(), "enrolment", 20))), 201);
        long id = session.get("id").asLong();
        String token = session.get("link").asText().replaceAll(".*s=", "");
        JsonNode codes = call(post("/api/admin/sessions/" + id + "/codes").with(admin).with(csrf())
                .contentType(MediaType.APPLICATION_JSON).content(body(Map.of("count", 5))), 200);
        for (int i = 0; i < 2; i++) {
            call(post("/api/feedback/sessions/" + token).contentType(MediaType.APPLICATION_JSON)
                    .content(body(Map.of("accessCode", codes.get("codes").get(i).asText(), "answers", answers(4)))), 200);
        }
        JsonNode res = call(post("/api/admin/sessions/" + id + "/close").with(admin).with(csrf()), 200);
        assertThat(res.get("message").asText()).contains("Too few responses");
        assertThat(reports.findBySessionId(id)).isEmpty();
        mvc.perform(get("/api/admin/alerts").with(admin))
                .andExpect(jsonPath("$[0].category").value("LOW_RESPONSES"));
        // Generating manually is refused with 422
        call(post("/api/admin/reports/generate/" + id).with(admin).with(csrf()), 422);
    }

    @Test
    @DisplayName("TC-IT-03 Dean rejects with a comment; Administrator regenerates and resubmits (FR18)")
    void rejectAndResubmit() throws Exception {
        fullSetupClosedWithReport();
        long reportId = reports.findAll().get(0).getId();
        var dean = user("dean").roles("DEAN");
        var admin = user("admin").roles("ADMIN");
        // A rejection without a comment is refused
        call(post("/api/dean/reports/" + reportId + "/reject").with(dean).with(csrf())
                .contentType(MediaType.APPLICATION_JSON).content(body(Map.of("comment", ""))), 400);
        JsonNode rejected = call(post("/api/dean/reports/" + reportId + "/reject").with(dean).with(csrf())
                .contentType(MediaType.APPLICATION_JSON).content(body(Map.of("comment", "Please check section C"))), 200);
        assertThat(rejected.get("status").asText()).isEqualTo("REJECTED");
        assertThat(rejected.get("deanComment").asText()).isEqualTo("Please check section C");
        // Email is never sent for a rejected report
        call(post("/api/admin/reports/" + reportId + "/email").with(admin).with(csrf()), 409);
        JsonNode again = call(post("/api/admin/reports/" + reportId + "/resubmit").with(admin).with(csrf()), 200);
        assertThat(again.get("status").asText()).isEqualTo("PENDING_APPROVAL");
    }

    private void fullSetupClosedWithReport() throws Exception {
        var admin = user("admin").roles("ADMIN");
        LocalDate today = LocalDate.now(java.time.ZoneId.of("Asia/Colombo"));
        call(post("/api/admin/modules").with(admin).with(csrf()).contentType(MediaType.APPLICATION_JSON)
                .content(body(Map.of("code", "EC3021", "name", "Software Engineering", "level", 3))), 201);
        JsonNode lic = call(post("/api/admin/lecturers").with(admin).with(csrf()).contentType(MediaType.APPLICATION_JSON)
                .content(body(Map.of("username", "lic.fernando", "fullName", "Dr. Amal Fernando",
                        "email", "amal@eng.sliit.lk"))), 201);
        JsonNode sem = call(post("/api/admin/semesters").with(admin).with(csrf()).contentType(MediaType.APPLICATION_JSON)
                .content(body(Map.of("name", "2026 S2", "startDate", "2026-07-13", "endDate", "2026-12-31"))), 201);
        JsonNode session = call(post("/api/admin/sessions").with(admin).with(csrf()).contentType(MediaType.APPLICATION_JSON)
                .content(body(Map.of("moduleCode", "EC3021", "lecturerId", lic.get("id").asLong(),
                        "semesterId", sem.get("id").asLong(), "openDate", today.toString(),
                        "closeDate", today.plusDays(3).toString(), "enrolment", 25))), 201);
        long id = session.get("id").asLong();
        String token = session.get("link").asText().replaceAll(".*s=", "");
        JsonNode codes = call(post("/api/admin/sessions/" + id + "/codes").with(admin).with(csrf())
                .contentType(MediaType.APPLICATION_JSON).content(body(Map.of("count", 8))), 200);
        for (int i = 0; i < 5; i++) {
            call(post("/api/feedback/sessions/" + token).contentType(MediaType.APPLICATION_JSON)
                    .content(body(Map.of("accessCode", codes.get("codes").get(i).asText(), "answers", answers(2 + i)))),
                    200);
        }
        call(post("/api/admin/sessions/" + id + "/close").with(admin).with(csrf()), 200);
    }
}
