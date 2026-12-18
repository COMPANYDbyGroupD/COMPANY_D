package com.companyd.studentfeedback.controller;

import com.companyd.studentfeedback.dto.Dtos.ReportDto;
import com.companyd.studentfeedback.dto.Dtos.SessionDto;
import com.companyd.studentfeedback.dto.Requests.AssignRequest;
import com.companyd.studentfeedback.dto.Requests.CodesRequest;
import com.companyd.studentfeedback.dto.Requests.SessionRequest;
import com.companyd.studentfeedback.model.FeedbackSession;
import com.companyd.studentfeedback.model.Report;
import com.companyd.studentfeedback.service.AccessCodeService;
import com.companyd.studentfeedback.service.QrCodeService;
import com.companyd.studentfeedback.service.ReportService;
import com.companyd.studentfeedback.service.SessionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Administrator session API: schedule, assign questions, codes, QR, close (FR7 to FR10). */
@RestController
@RequestMapping("/api/admin/sessions")
public class AdminSessionController {

    private final SessionService sessions;
    private final AccessCodeService codes;
    private final QrCodeService qr;
    private final ReportService reports;

    /**
     * Creates the controller.
     *
     * @param sessions session service
     * @param codes    access code service
     * @param qr       QR code service
     * @param reports  report service
     */
    public AdminSessionController(SessionService sessions, AccessCodeService codes, QrCodeService qr,
                                  ReportService reports) {
        this.sessions = sessions;
        this.codes = codes;
        this.qr = qr;
        this.reports = reports;
    }

    /**
     * Lists sessions.
     *
     * @return sessions with counts
     */
    @GetMapping
    public List<SessionDto> list() {
        return sessions.all().stream().map(this::dto).toList();
    }

    /**
     * Schedules a session.
     *
     * @param r form
     * @param p current user
     * @return saved session
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SessionDto create(@Valid @RequestBody SessionRequest r, Principal p) {
        return dto(sessions.create(r.moduleCode(), r.lecturerId(), r.semesterId(), r.openDate(), r.closeDate(),
                r.enrolment(), r.questionIds(), p.getName()));
    }

    /**
     * Changes dates and enrolment.
     *
     * @param id session ID
     * @param r  form (module, LIC and semester are ignored)
     * @param p  current user
     * @return updated session
     */
    @PutMapping("/{id}")
    public SessionDto reschedule(@PathVariable Long id, @Valid @RequestBody SessionRequest r, Principal p) {
        return dto(sessions.reschedule(id, r.openDate(), r.closeDate(), r.enrolment(), p.getName()));
    }

    /**
     * Assigns the question set.
     *
     * @param id session ID
     * @param r  question IDs in order
     * @param p  current user
     * @return updated session
     */
    @PutMapping("/{id}/questions")
    public SessionDto assign(@PathVariable Long id, @Valid @RequestBody AssignRequest r, Principal p) {
        return dto(sessions.assignQuestions(id, r.questionIds(), p.getName()));
    }

    /**
     * Generates single-use access codes. The plain codes appear only in this response.
     *
     * @param id session ID
     * @param r  number of codes
     * @param p  current user
     * @return codes and the student link
     */
    @PostMapping("/{id}/codes")
    public Map<String, Object> generateCodes(@PathVariable Long id, @Valid @RequestBody CodesRequest r, Principal p) {
        FeedbackSession s = sessions.get(id);
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("link", sessions.studentLink(s));
        body.put("codes", codes.generate(s, r.count(), p.getName()));
        return body;
    }

    /**
     * QR code image of the student link.
     *
     * @param id session ID
     * @return PNG
     */
    @GetMapping(value = "/{id}/qr.png", produces = MediaType.IMAGE_PNG_VALUE)
    public byte[] qrCode(@PathVariable Long id) {
        return qr.png(sessions.studentLink(sessions.get(id)), 360);
    }

    /**
     * Closes a session and generates its report if enough responses.
     *
     * @param id session ID
     * @param p  current user
     * @return the report, or 200 with a message when below the threshold
     */
    @PostMapping("/{id}/close")
    public ResponseEntity<Object> close(@PathVariable Long id, Principal p) {
        Optional<Report> report = sessions.close(id, p.getName());
        if (report.isPresent()) {
            return ResponseEntity.ok(ReportDto.from(report.get()));
        }
        return ResponseEntity.ok(Map.of("message",
                "Session closed. Too few responses for a report; see Alerts."));
    }

    private SessionDto dto(FeedbackSession s) {
        Report report = reports.forSession(s.getId()).orElse(null);
        return SessionDto.from(s, sessions.responseCount(s.getId()), codes.usage(s.getId()), sessions.studentLink(s),
                report);
    }
}
