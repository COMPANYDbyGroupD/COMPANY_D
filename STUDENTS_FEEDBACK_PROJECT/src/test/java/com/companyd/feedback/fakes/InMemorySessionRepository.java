package com.companyd.feedback.fakes;

import com.companyd.feedback.model.FeedbackSession;
import com.companyd.feedback.repository.SessionRepository;
import java.util.ArrayList;

/** Test version of SessionRepository. */
public class InMemorySessionRepository implements SessionRepository {

    private final ArrayList<FeedbackSession> sessions = new ArrayList<FeedbackSession>();
    private long nextId = 1;

    @Override
    public ArrayList<FeedbackSession> findAll() {
        return new ArrayList<FeedbackSession>(sessions);
    }

    @Override
    public FeedbackSession findById(long id) {
        for (FeedbackSession s : sessions) {
            if (s.getId() == id) {
                return s;
            }
        }
        return null;
    }

    @Override
    public FeedbackSession findByToken(String token) {
        for (FeedbackSession s : sessions) {
            if (s.getPublicToken().equals(token)) {
                return s;
            }
        }
        return null;
    }

    @Override
    public void save(FeedbackSession session) {
        if (session.getId() == 0) {
            session.setId(nextId++);
            sessions.add(session);
        }
    }
}
