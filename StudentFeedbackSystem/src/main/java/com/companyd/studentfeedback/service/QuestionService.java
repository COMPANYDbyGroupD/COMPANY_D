package com.companyd.studentfeedback.service;

import com.companyd.studentfeedback.exception.ResourceNotFoundException;
import com.companyd.studentfeedback.model.MultipleChoiceQuestion;
import com.companyd.studentfeedback.model.Question;
import com.companyd.studentfeedback.model.QuestionType;
import com.companyd.studentfeedback.repository.QuestionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Manages the question bank: add, edit, deactivate (FR8). */
@Service
public class QuestionService {

    private final QuestionRepository repository;
    private final AuditLogService audit;

    /**
     * Creates the service.
     *
     * @param repository question repository
     * @param audit      audit log
     */
    public QuestionService(QuestionRepository repository, AuditLogService audit) {
        this.repository = repository;
        this.audit = audit;
    }

    /**
     * Adds a question.
     *
     * @param type         type
     * @param prompt       text
     * @param section      section
     * @param mandatory    required flag
     * @param displayOrder position
     * @param options      options for multiple choice
     * @param actor        staff username
     * @return saved question
     */
    @Transactional
    public Question create(QuestionType type, String prompt, String section, boolean mandatory, int displayOrder,
                           List<String> options, String actor) {
        Question saved = repository.save(QuestionFactory.create(type, prompt, section, mandatory, displayOrder,
                options));
        audit.record("QUESTION", saved.getId(), "CREATED", null, null, actor, type.name());
        return saved;
    }

    /**
     * Edits a question. The type cannot change; create a new question instead.
     *
     * @param id           question ID
     * @param prompt       text
     * @param section      section
     * @param mandatory    required flag
     * @param displayOrder position
     * @param options      options for multiple choice
     * @param actor        staff username
     * @return updated question
     */
    @Transactional
    public Question update(Long id, String prompt, String section, boolean mandatory, int displayOrder,
                           List<String> options, String actor) {
        Question q = get(id);
        q.setPrompt(prompt);
        q.setSection(section);
        q.setMandatory(mandatory);
        q.setDisplayOrder(displayOrder);
        if (q instanceof MultipleChoiceQuestion mcq && options != null && !options.isEmpty()) {
            mcq.setOptions(options);
        }
        audit.record("QUESTION", id, "UPDATED", null, null, actor, null);
        return q;
    }

    /**
     * Activates or deactivates a question.
     *
     * @param id     question ID
     * @param active new state
     * @param actor  staff username
     * @return updated question
     */
    @Transactional
    public Question setActive(Long id, boolean active, String actor) {
        Question q = get(id);
        if (active) {
            q.activate();
        } else {
            q.deactivate();
        }
        audit.record("QUESTION", id, active ? "ACTIVATED" : "DEACTIVATED", null, null, actor, null);
        return q;
    }

    /**
     * Finds a question.
     *
     * @param id question ID
     * @return question
     */
    @Transactional(readOnly = true)
    public Question get(Long id) {
        return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Question", id));
    }

    /**
     * All questions in display order.
     *
     * @return questions
     */
    @Transactional(readOnly = true)
    public List<Question> all() {
        return repository.findAllByOrderByDisplayOrderAsc();
    }

    /**
     * Active questions in display order.
     *
     * @return active questions
     */
    @Transactional(readOnly = true)
    public List<Question> active() {
        return repository.findByActiveTrueOrderByDisplayOrderAsc();
    }
}
