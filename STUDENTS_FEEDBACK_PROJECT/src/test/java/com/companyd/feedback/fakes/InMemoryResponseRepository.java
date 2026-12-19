package com.companyd.feedback.fakes;

import com.companyd.feedback.model.FeedbackResponse;
import com.companyd.feedback.repository.ResponseRepository;
import java.util.ArrayList;

/** Test version of ResponseRepository. Can be told to fail, to test what happens then. */
public class InMemoryResponseRepository implements ResponseRepository {

    private final ArrayList<FeedbackResponse> responses = new ArrayList<FeedbackResponse>();
    public boolean failNextSave = false;

    @Override
    public void save(FeedbackResponse response) {
        if (failNextSave) {
            failNextSave = false;
            throw new IllegalStateException("database is down");
        }
        responses.add(response);
    }

    @Override
    public ArrayList<FeedbackResponse> findBySession(long sessionId) {
        ArrayList<FeedbackResponse> list = new ArrayList<FeedbackResponse>();
        for (FeedbackResponse r : responses) {
            if (r.getSessionId() == sessionId) {
                list.add(r);
            }
        }
        return list;
    }

    @Override
    public int countBySession(long sessionId) {
        return findBySession(sessionId).size();
    }

    @Override
    public int countAll() {
        return responses.size();
    }
}
