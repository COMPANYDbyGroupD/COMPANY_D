package com.companyd.studentfeedback.repository;

import com.companyd.studentfeedback.model.FeedbackResponse;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/** Data access for anonymous responses. */
public interface ResponseRepository extends JpaRepository<FeedbackResponse, String> {

    /**
     * All responses of a session. Callers shuffle the list before use.
     *
     * @param sessionId session ID
     * @return responses
     */
    List<FeedbackResponse> findBySessionId(Long sessionId);

    /**
     * Number of responses of a session.
     *
     * @param sessionId session ID
     * @return count
     */
    long countBySessionId(Long sessionId);
}
