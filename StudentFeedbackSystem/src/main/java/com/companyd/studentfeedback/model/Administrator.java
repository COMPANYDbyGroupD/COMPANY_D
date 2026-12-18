package com.companyd.studentfeedback.model;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

/** Faculty administrator who sets up modules, sessions, questions and reports. */
@Entity
@DiscriminatorValue("ADMIN")
public class Administrator extends User {

    /** Required by JPA. */
    protected Administrator() {
    }

    /**
     * Creates an administrator.
     *
     * @param username login name
     * @param fullName display name
     * @param email    contact address
     */
    public Administrator(String username, String fullName, String email) {
        super(username, fullName, email);
    }

    @Override
    public Role getRole() {
        return Role.ADMIN;
    }
}
