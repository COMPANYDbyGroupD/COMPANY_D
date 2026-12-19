package com.companyd.feedback.fakes;

import com.companyd.feedback.model.LecturerInCharge;
import com.companyd.feedback.model.User;
import com.companyd.feedback.repository.UserRepository;
import java.util.ArrayList;

/** Test version of UserRepository that keeps users in a list instead of a database. */
public class InMemoryUserRepository implements UserRepository {

    private final ArrayList<User> users = new ArrayList<User>();
    private long nextId = 1;

    @Override
    public User findById(long id) {
        for (User u : users) {
            if (u.getId() == id) {
                return u;
            }
        }
        return null;
    }

    @Override
    public User findByUsername(String username) {
        for (User u : users) {
            if (u.getUsername().equals(username)) {
                return u;
            }
        }
        return null;
    }

    @Override
    public ArrayList<LecturerInCharge> findAllLecturers() {
        ArrayList<LecturerInCharge> list = new ArrayList<LecturerInCharge>();
        for (User u : users) {
            if (u instanceof LecturerInCharge) {
                list.add((LecturerInCharge) u);
            }
        }
        return list;
    }

    @Override
    public void save(User user) {
        if (user.getId() == 0) {
            user.setId(nextId++);
            users.add(user);
        }
    }
}
