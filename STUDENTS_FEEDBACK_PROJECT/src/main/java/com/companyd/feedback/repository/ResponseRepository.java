package com.companyd.feedback.repository;

import com.companyd.feedback.model.FeedbackResponse;
import java.util.ArrayList;

/**
 * Stores anonymous responses with their answers.
 * Branch: feature/d1-persistence (Edirisinghe)
 */
public interface ResponseRepository {

    void save(FeedbackResponse response);

    ArrayList<FeedbackResponse> findBySession(long sessionId);

    int countBySession(long sessionId);

    int countAll();
}
