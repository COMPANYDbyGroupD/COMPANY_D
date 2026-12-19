package com.companyd.feedback.repository;

import com.companyd.feedback.model.FeedbackSession;
import java.util.ArrayList;

/**
 * Stores feedback sessions.
 * Branch: feature/d1-persistence (Edirisinghe)
 */
public interface SessionRepository {

    /** Newest first. */
    ArrayList<FeedbackSession> findAll();

    FeedbackSession findById(long id);

    FeedbackSession findByToken(String publicToken);

    /** Inserts when the id is 0, otherwise updates. */
    void save(FeedbackSession session);
}
