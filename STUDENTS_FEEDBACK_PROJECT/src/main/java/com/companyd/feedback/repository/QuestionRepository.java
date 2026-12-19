package com.companyd.feedback.repository;

import com.companyd.feedback.model.Question;
import java.util.ArrayList;

/**
 * Stores questions of all three types.
 * Branch: feature/d1-persistence (Edirisinghe)
 */
public interface QuestionRepository {

    /** All questions in display order. */
    ArrayList<Question> findAll();

    Question findById(long id);

    /** Inserts when the id is 0, otherwise updates. */
    void save(Question question);
}
