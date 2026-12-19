package com.companyd.feedback.fakes;

import com.companyd.feedback.model.Question;
import com.companyd.feedback.repository.QuestionRepository;
import java.util.ArrayList;

/** Test version of QuestionRepository. */
public class InMemoryQuestionRepository implements QuestionRepository {

    private final ArrayList<Question> questions = new ArrayList<Question>();
    private long nextId = 1;

    @Override
    public ArrayList<Question> findAll() {
        ArrayList<Question> list = new ArrayList<Question>(questions);
        list.sort((a, b) -> a.getDisplayOrder() - b.getDisplayOrder());
        return list;
    }

    @Override
    public Question findById(long id) {
        for (Question q : questions) {
            if (q.getId() == id) {
                return q;
            }
        }
        return null;
    }

    @Override
    public void save(Question question) {
        if (question.getId() == 0) {
            question.setId(nextId++);
            questions.add(question);
        }
    }
}
