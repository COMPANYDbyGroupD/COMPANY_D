package com.companyd.studentfeedback.model;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

/** Dean (or relevant officer) who approves or rejects reports (FR17). */
@Entity
@DiscriminatorValue("DEAN")
public class Dean extends User {

    /** Required by JPA. */
    protected Dean() {
    }

    /**
     * Creates a dean account.
     *
     * @param username login name
     * @param fullName display name printed on approved reports
     * @param email    contact address
     */
    public Dean(String username, String fullName, String email) {
        super(username, fullName, email);
    }

    @Override
    public Role getRole() {
        return Role.DEAN;
    }
}
