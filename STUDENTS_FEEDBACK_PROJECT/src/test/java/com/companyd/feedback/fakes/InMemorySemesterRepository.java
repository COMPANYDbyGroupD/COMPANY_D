package com.companyd.feedback.fakes;

import com.companyd.feedback.model.Semester;
import com.companyd.feedback.repository.SemesterRepository;
import java.util.ArrayList;

/** Test version of SemesterRepository. */
public class InMemorySemesterRepository implements SemesterRepository {

    private final ArrayList<Semester> semesters = new ArrayList<Semester>();
    private long nextId = 1;

    @Override
    public ArrayList<Semester> findAll() {
        return new ArrayList<Semester>(semesters);
    }

    @Override
    public Semester findById(long id) {
        for (Semester s : semesters) {
            if (s.getId() == id) {
                return s;
            }
        }
        return null;
    }

    @Override
    public void insert(Semester semester) {
        semester.setId(nextId++);
        semesters.add(semester);
    }
}
