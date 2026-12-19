package com.companyd.feedback.fakes;

import com.companyd.feedback.model.CourseModule;
import com.companyd.feedback.repository.ModuleRepository;
import java.util.ArrayList;

/** Test version of ModuleRepository. */
public class InMemoryModuleRepository implements ModuleRepository {

    private final ArrayList<CourseModule> modules = new ArrayList<CourseModule>();

    @Override
    public ArrayList<CourseModule> findAll() {
        return new ArrayList<CourseModule>(modules);
    }

    @Override
    public CourseModule findByCode(String code) {
        for (CourseModule m : modules) {
            if (m.getCode().equals(code)) {
                return m;
            }
        }
        return null;
    }

    @Override
    public void insert(CourseModule module) {
        modules.add(module);
    }

    @Override
    public void update(CourseModule module) {
        // the object in the list is the same object, so nothing to do
    }
}
