package com.companyd.studentfeedback.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;

import java.security.SecureRandom;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;

/**
 * One feedback window for one module + LIC + semester (FR2, FR7, FR10).
 *
 * <p>The {@code publicToken} is the random value in the student link and QR code,
 * so session IDs are never guessable from the URL.</p>
 */
@Entity
@Table(name = "feedback_sessions")
public class FeedbackSession {

    private static final SecureRandom RANDOM = new SecureRandom();

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.EAGER)
    @JoinColumn(name = "module_code")
    private CourseModule module;

    @ManyToOne(optional = false, fetch = FetchType.EAGER)
    @JoinColumn(name = "lecturer_id")
    private LecturerInCharge lecturer;

    @ManyToOne(optional = false, fetch = FetchType.EAGER)
    @JoinColumn(name = "semester_id")
    private Semester semester;

    @Column(name = "open_date", nullable = false)
    private LocalDate openDate;

    @Column(name = "close_date", nullable = false)
    private LocalDate closeDate;

    @Column(nullable = false)
    private int enrolment;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private SessionStatus status = SessionStatus.SCHEDULED;

    @Column(name = "public_token", nullable = false, unique = true, length = 32)
    private String publicToken;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(name = "session_questions",
            joinColumns = @JoinColumn(name = "session_id"),
            inverseJoinColumns = @JoinColumn(name = "question_id"))
    @OrderColumn(name = "question_order")
    private List<Question> questions = new ArrayList<>();

    /** Required by JPA. */
    protected FeedbackSession() {
    }

    /**
     * Creates a session.
     *
     * @param module    the module
     * @param lecturer  the module's LIC
     * @param semester  the semester
     * @param openDate  first day feedback is accepted
     * @param closeDate last day feedback is accepted
     * @param enrolment number of enrolled students, used for the response rate (FR12)
     */
    public FeedbackSession(CourseModule module, LecturerInCharge lecturer, Semester semester,
                           LocalDate openDate, LocalDate closeDate, int enrolment) {
        if (module == null || lecturer == null || semester == null) {
            throw new IllegalArgumentException("Module, lecturer and semester are required");
        }
        this.module = module;
        this.lecturer = lecturer;
        this.semester = semester;
        setDates(openDate, closeDate);
        setEnrolment(enrolment);
        byte[] bytes = new byte[12];
        RANDOM.nextBytes(bytes);
        this.publicToken = HexFormat.of().formatHex(bytes);
    }

    /**
     * Whether feedback can be submitted on the given day.
     *
     * @param day the date to test
     * @return true when the session is not closed and the day is inside the window
     */
    public boolean isAcceptingOn(LocalDate day) {
        return status != SessionStatus.CLOSED && !day.isBefore(openDate) && !day.isAfter(closeDate);
    }

    /** Closes the session so it no longer accepts feedback (FR9). */
    public void close() {
        this.status = SessionStatus.CLOSED;
    }

    /**
     * Replaces the question set (FR8).
     *
     * @param newQuestions active questions in display order
     */
    public void assignQuestions(List<Question> newQuestions) {
        if (newQuestions == null || newQuestions.isEmpty()) {
            throw new IllegalArgumentException("A session needs at least one question");
        }
        if (newQuestions.stream().anyMatch(q -> !q.isActive())) {
            throw new IllegalArgumentException("Deactivated questions cannot be assigned to a session");
        }
        questions.clear();
        questions.addAll(newQuestions);
    }

    /**
     * Sets the window.
     *
     * @param open  first day
     * @param close last day, on or after the first
     */
    public void setDates(LocalDate open, LocalDate close) {
        if (open == null || close == null || close.isBefore(open)) {
            throw new IllegalArgumentException("Close date must be on or after the open date");
        }
        this.openDate = open;
        this.closeDate = close;
    }

    /**
     * Sets the enrolment.
     *
     * @param enrolment positive number of students
     */
    public void setEnrolment(int enrolment) {
        if (enrolment < 1 || enrolment > 2000) {
            throw new IllegalArgumentException("Enrolment must be between 1 and 2000");
        }
        this.enrolment = enrolment;
    }

    public Long getId() {
        return id;
    }

    public CourseModule getModule() {
        return module;
    }

    public LecturerInCharge getLecturer() {
        return lecturer;
    }

    public Semester getSemester() {
        return semester;
    }

    public LocalDate getOpenDate() {
        return openDate;
    }

    public LocalDate getCloseDate() {
        return closeDate;
    }

    public int getEnrolment() {
        return enrolment;
    }

    public SessionStatus getStatus() {
        return status;
    }

    public String getPublicToken() {
        return publicToken;
    }

    /**
     * Questions in display order.
     *
     * @return unmodifiable list
     */
    public List<Question> getQuestions() {
        return List.copyOf(questions);
    }
}
