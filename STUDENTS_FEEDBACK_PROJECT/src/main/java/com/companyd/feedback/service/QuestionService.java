package com.companyd.feedback.service;

import com.companyd.feedback.exception.NotFoundException;
import com.companyd.feedback.exception.ValidationException;
import com.companyd.feedback.model.FeedbackSession;
import com.companyd.feedback.model.MultipleChoiceQuestion;
import com.companyd.feedback.model.Question;
import com.companyd.feedback.model.QuestionType;
import com.companyd.feedback.repository.QuestionRepository;
import java.util.ArrayList;

/**
 * Add, edit and deactivate questions (FR8).
 * Branch: feature/d2-admin-question-management (Dilshan)
 */
public class QuestionService {

    private final QuestionRepository repository;
    private final AuditService audit;

    public QuestionService(QuestionRepository repository, AuditService audit) {
        this.repository = repository;
        this.audit = audit;
    }

    public ArrayList<Question> all() {
        return repository.findAll();
    }

    /** Ids of all active questions in display order: the default set for a new session. */
    public ArrayList<Long> activeIds() {
        ArrayList<Long> ids = new ArrayList<Long>();
        for (Question q : repository.findAll()) {
            if (q.isActive()) {
                ids.add(q.getId());
            }
        }
        return ids;
    }

    public Question find(long id) throws NotFoundException {
        Question q = repository.findById(id);
        if (q == null) {
            throw new NotFoundException("Question " + id + " was not found.");
        }
        return q;
    }

    /** The questions of a session, in the order the session lists them. */
    public ArrayList<Question> forSession(FeedbackSession session) {
        ArrayList<Question> list = new ArrayList<Question>();
        for (Long id : session.getQuestionIds()) {
            Question q = repository.findById(id);
            if (q != null) {
                list.add(q);
            }
        }
        return list;
    }

    public Question add(QuestionType type, String prompt, String section, boolean mandatory, int order,
                        ArrayList<String> options, String actor) throws ValidationException {
        Question q;
        try {
            q = QuestionFactory.create(type, prompt, section, mandatory, order, options);
        } catch (IllegalArgumentException e) {
            throw new ValidationException(e.getMessage());
        }
        repository.save(q);
        audit.log(actor, "QUESTION", String.valueOf(q.getId()), "CREATED", null, type.name(), q.getPrompt());
        return q;
    }

    /** The type cannot change, because old answers were given for that type. */
    public Question update(long id, String prompt, String section, boolean mandatory, int order,
                           ArrayList<String> options, String actor) throws NotFoundException, ValidationException {
        Question q = find(id);
        try {
            q.setPrompt(prompt);
            q.setSection(section);
            q.setMandatory(mandatory);
            q.setDisplayOrder(order);
            if (q instanceof MultipleChoiceQuestion) {
                ((MultipleChoiceQuestion) q).setOptions(options);
            }
        } catch (IllegalArgumentException e) {
            throw new ValidationException(e.getMessage());
        }
        repository.save(q);
        audit.log(actor, "QUESTION", String.valueOf(id), "UPDATED", null, null, q.getPrompt());
        return q;
    }

    public void setActive(long id, boolean active, String actor) throws NotFoundException {
        Question q = find(id);
        q.setActive(active);
        repository.save(q);
        audit.log(actor, "QUESTION", String.valueOf(id), active ? "ACTIVATED" : "DEACTIVATED", null, null, null);
    }
}
