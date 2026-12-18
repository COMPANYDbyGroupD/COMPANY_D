package com.companyd.studentfeedback.repository;

import com.companyd.studentfeedback.model.Report;
import com.companyd.studentfeedback.model.ReportStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/** Data access for reports. */
public interface ReportRepository extends JpaRepository<Report, Long> {

    /**
     * Reports in a given state, newest first.
     *
     * @param status state
     * @return reports
     */
    List<Report> findByStatusOrderByIdDesc(ReportStatus status);

    /**
     * All reports, newest first.
     *
     * @return reports
     */
    List<Report> findAllByOrderByIdDesc();

    /**
     * The report of a session, if generated.
     *
     * @param sessionId session ID
     * @return the report if present
     */
    Optional<Report> findBySessionId(Long sessionId);

    /**
     * Approved reports of one lecturer.
     *
     * @param lecturerId lecturer ID
     * @param status     state to match
     * @return reports
     */
    List<Report> findBySessionLecturerIdAndStatusOrderByIdDesc(Long lecturerId, ReportStatus status);
}
