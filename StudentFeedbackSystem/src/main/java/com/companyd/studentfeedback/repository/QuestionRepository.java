package com.companyd.studentfeedback.repository;

import com.companyd.studentfeedback.model.Question;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/** Data access for questions. */
public interface QuestionRepository extends JpaRepository<Question, Long> {

    /**
     * All questions in display order.
     *
     * @return questions
     */
    List<Question> findAllByOrderByDisplayOrderAsc();

    /**
     * Active questions in display order.
     *
     * @return active questions
     */
    List<Question> findByActiveTrueOrderByDisplayOrderAsc();
}
