package com.companyd.studentfeedback.dto;

import com.companyd.studentfeedback.model.AdminAlert;
import com.companyd.studentfeedback.model.AuditLogEntry;
import com.companyd.studentfeedback.model.CourseModule;
import com.companyd.studentfeedback.model.EmailDelivery;
import com.companyd.studentfeedback.model.FeedbackSession;
import com.companyd.studentfeedback.model.LecturerInCharge;
import com.companyd.studentfeedback.model.MultipleChoiceQuestion;
import com.companyd.studentfeedback.model.Question;
import com.companyd.studentfeedback.model.Report;
import com.companyd.studentfeedback.model.Semester;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Response bodies sent to the browsers. Entities are never returned directly,
 * so no password hash or internal field can leak.
 */
public final class Dtos {

    private Dtos() {
    }

    /**
     * Module view.
     *
     * @param code  code
     * @param name  title
     * @param level level
     */
    public record ModuleDto(String code, String name, int level) {
        /**
         * Maps an entity.
         *
         * @param m module
         * @return view
         */
        public static ModuleDto from(CourseModule m) {
            return new ModuleDto(m.getCode(), m.getName(), m.getLevel());
        }
    }

    /**
     * Lecturer view.
     *
     * @param id          ID
     * @param username    login
     * @param fullName    name
     * @param email       report address
     * @param department  department
     * @param portalLogin whether the LIC can log in
     */
    public record LecturerDto(Long id, String username, String fullName, String email, String department,
                              boolean portalLogin) {
        /**
         * Maps an entity.
         *
         * @param l lecturer
         * @return view
         */
        public static LecturerDto from(LecturerInCharge l) {
            return new LecturerDto(l.getId(), l.getUsername(), l.getFullName(), l.getEmail(), l.getDepartment(),
                    l.canLogin());
        }
    }

    /**
     * Semester view.
     *
     * @param id        ID
     * @param name      label
     * @param startDate first day
     * @param endDate   last day
     */
    public record SemesterDto(Long id, String name, LocalDate startDate, LocalDate endDate) {
        /**
         * Maps an entity.
         *
         * @param s semester
         * @return view
         */
        public static SemesterDto from(Semester s) {
            return new SemesterDto(s.getId(), s.getName(), s.getStartDate(), s.getEndDate());
        }
    }

    /**
     * Question view.
     *
     * @param id           ID
     * @param prompt       text
     * @param type         type
     * @param section      section
     * @param mandatory    required flag
     * @param active       active flag
     * @param displayOrder position
     * @param options      options (multiple choice only)
     */
    public record QuestionDto(Long id, String prompt, String type, String section, boolean mandatory,
                              boolean active, int displayOrder, List<String> options) {
        /**
         * Maps an entity.
         *
         * @param q question
         * @return view
         */
        public static QuestionDto from(Question q) {
            List<String> opts = q instanceof MultipleChoiceQuestion m ? m.getOptions() : List.of();
            return new QuestionDto(q.getId(), q.getPrompt(), q.getType().name(), q.getSection(), q.isMandatory(),
                    q.isActive(), q.getDisplayOrder(), opts);
        }
    }

    /**
     * Session view for the admin panel.
     *
     * @param id            ID
     * @param moduleCode    module code
     * @param moduleName    module title
     * @param lecturerId    LIC ID
     * @param lecturerName  LIC name
     * @param semesterId    semester ID
     * @param semesterName  semester label
     * @param openDate      open date
     * @param closeDate     close date
     * @param enrolment     enrolment
     * @param status        status
     * @param responses     responses so far
     * @param codesIssued   access codes issued
     * @param codesUsed     access codes used
     * @param link          student link
     * @param questionIds   assigned questions in order
     * @param reportId      report ID or null
     * @param reportStatus  report status or null
     */
    public record SessionDto(Long id, String moduleCode, String moduleName, Long lecturerId, String lecturerName,
                             Long semesterId, String semesterName, LocalDate openDate, LocalDate closeDate,
                             int enrolment, String status, long responses, long codesIssued, long codesUsed,
                             String link, List<Long> questionIds, Long reportId, String reportStatus) {
        /**
         * Maps an entity with its counts.
         *
         * @param s         session
         * @param responses responses so far
         * @param usage     codes issued and used
         * @param link      student link
         * @param report    report or null
         * @return view
         */
        public static SessionDto from(FeedbackSession s, long responses, long[] usage, String link, Report report) {
            return new SessionDto(s.getId(), s.getModule().getCode(), s.getModule().getName(),
                    s.getLecturer().getId(), s.getLecturer().getFullName(), s.getSemester().getId(),
                    s.getSemester().getName(), s.getOpenDate(), s.getCloseDate(), s.getEnrolment(),
                    s.getStatus().name(), responses, usage[0], usage[1], link,
                    s.getQuestions().stream().map(Question::getId).toList(),
                    report == null ? null : report.getId(), report == null ? null : report.getStatus().name());
        }
    }

    /**
     * Student form view: only what a student needs, nothing about other students.
     *
     * @param moduleCode   module code
     * @param moduleName   module title
     * @param lecturerName LIC name
     * @param semesterName semester label
     * @param closeDate    last day
     * @param open         whether feedback is accepted today
     * @param questions    questions in order
     */
    public record FormDto(String moduleCode, String moduleName, String lecturerName, String semesterName,
                          LocalDate closeDate, boolean open, List<QuestionDto> questions) {
        /**
         * Maps a session.
         *
         * @param s    session
         * @param open open flag
         * @return view
         */
        public static FormDto from(FeedbackSession s, boolean open) {
            return new FormDto(s.getModule().getCode(), s.getModule().getName(), s.getLecturer().getFullName(),
                    s.getSemester().getName(), s.getCloseDate(), open,
                    s.getQuestions().stream().map(QuestionDto::from).toList());
        }
    }

    /**
     * Report view.
     *
     * @param id            ID
     * @param sessionId     session ID
     * @param moduleCode    module code
     * @param moduleName    module title
     * @param lecturerName  LIC
     * @param semesterName  semester
     * @param status        status
     * @param responses     responses analysed
     * @param enrolment     enrolment
     * @param overallScore  overall score
     * @param generatedDate generation date
     * @param decidedBy     Dean name
     * @param decisionDate  decision date
     * @param deanComment   rejection comment
     * @param fileName      PDF file name
     */
    public record ReportDto(Long id, Long sessionId, String moduleCode, String moduleName, String lecturerName,
                            String semesterName, String status, int responses, int enrolment, Double overallScore,
                            LocalDate generatedDate, String decidedBy, LocalDate decisionDate, String deanComment,
                            String fileName) {
        /**
         * Maps an entity.
         *
         * @param r report
         * @return view
         */
        public static ReportDto from(Report r) {
            FeedbackSession s = r.getSession();
            String file = r.getFilePath() == null ? null : java.nio.file.Path.of(r.getFilePath()).getFileName().toString();
            return new ReportDto(r.getId(), s.getId(), s.getModule().getCode(), s.getModule().getName(),
                    s.getLecturer().getFullName(), s.getSemester().getName(), r.getStatus().name(),
                    r.getResponseCount(), s.getEnrolment(), r.getOverallScore(), r.getGeneratedDate(),
                    r.getDecidedBy(), r.getDecisionDate(), r.getDeanComment(), file);
        }
    }

    /**
     * Email delivery view.
     *
     * @param id            ID
     * @param reportId      report
     * @param moduleCode    module
     * @param recipient     address
     * @param status        SENT, FAILED or RETRYING
     * @param attempts      attempts made
     * @param lastError     last error
     * @param lastAttemptAt time of last attempt
     */
    public record DeliveryDto(Long id, Long reportId, String moduleCode, String recipient, String status,
                              int attempts, String lastError, LocalDateTime lastAttemptAt) {
        /**
         * Maps an entity.
         *
         * @param d delivery
         * @return view
         */
        public static DeliveryDto from(EmailDelivery d) {
            return new DeliveryDto(d.getId(), d.getReport().getId(), d.getReport().getSession().getModule().getCode(),
                    d.getRecipient(), d.getStatus().name(), d.getAttempts(), d.getLastError(), d.getLastAttemptAt());
        }
    }

    /**
     * Audit entry view.
     *
     * @param id         ID
     * @param timestamp  when
     * @param actor      who
     * @param entityType record kind
     * @param entityId   record ID
     * @param action     what
     * @param oldValue   old status
     * @param newValue   new status
     * @param details    details
     */
    public record AuditDto(Long id, LocalDateTime timestamp, String actor, String entityType, String entityId,
                           String action, String oldValue, String newValue, String details) {
        /**
         * Maps an entity.
         *
         * @param a entry
         * @return view
         */
        public static AuditDto from(AuditLogEntry a) {
            return new AuditDto(a.getId(), a.getTimestamp(), a.getActor(), a.getEntityType(), a.getEntityId(),
                    a.getAction(), a.getOldValue(), a.getNewValue(), a.getDetails());
        }
    }

    /**
     * Alert view.
     *
     * @param id        ID
     * @param category  category
     * @param message   text
     * @param createdAt when
     */
    public record AlertDto(Long id, String category, String message, LocalDateTime createdAt) {
        /**
         * Maps an entity.
         *
         * @param a alert
         * @return view
         */
        public static AlertDto from(AdminAlert a) {
            return new AlertDto(a.getId(), a.getCategory(), a.getMessage(), a.getCreatedAt());
        }
    }
}
