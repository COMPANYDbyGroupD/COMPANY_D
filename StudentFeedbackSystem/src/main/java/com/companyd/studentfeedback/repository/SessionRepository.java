package com.companyd.studentfeedback.repository;

import com.companyd.studentfeedback.model.FeedbackSession;
import com.companyd.studentfeedback.model.SessionStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/** Data access for feedback sessions. */
public interface SessionRepository extends JpaRepository<FeedbackSession, Long> {

    /**
     * Finds the session behind a student link.
     *
     * @param publicToken random token from the link or QR code
     * @return the session if present
     */
    Optional<FeedbackSession> findByPublicToken(String publicToken);

    /**
     * Sessions still open after their close date (used by the scheduler).
     *
     * @param status status to match
     * @param date   sessions closing before this date
     * @return matching sessions
     */
    List<FeedbackSession> findByStatusAndCloseDateBefore(SessionStatus status, LocalDate date);

    /**
     * Sessions of one lecturer.
     *
     * @param lecturerId lecturer ID
     * @return sessions
     */
    List<FeedbackSession> findByLecturerId(Long lecturerId);
}
