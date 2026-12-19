package com.companyd.feedback.repository;

import com.companyd.feedback.model.LecturerInCharge;
import com.companyd.feedback.model.User;
import java.util.ArrayList;

/**
 * Stores staff users. Interface, so tests can use a simple in-memory version.
 * Branch: feature/d1-persistence (Edirisinghe)
 */
public interface UserRepository {

    User findById(long id);

    User findByUsername(String username);

    ArrayList<LecturerInCharge> findAllLecturers();

    /** Inserts when the id is 0, otherwise updates. */
    void save(User user);
}
