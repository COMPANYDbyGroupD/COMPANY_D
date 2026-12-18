package com.companyd.studentfeedback.model;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

/**
 * Lecturer in Charge of a module. Receives approved reports by email and may
 * optionally log in to read their own approved reports.
 */
@Entity
@DiscriminatorValue("LIC")
public class LecturerInCharge extends User {

    @Column(length = 120)
    private String department;

    /** Required by JPA. */
    protected LecturerInCharge() {
    }

    /**
     * Creates a lecturer record.
     *
     * @param username   login name (used even if the LIC never logs in)
     * @param fullName   name printed on reports
     * @param email      address the approved report is sent to
     * @param department department name, may be null
     */
    public LecturerInCharge(String username, String fullName, String email, String department) {
        super(username, fullName, email);
        this.department = department;
    }

    @Override
    public Role getRole() {
        return Role.LIC;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    /**
     * Surname used in report file names.
     *
     * @return last word of the full name, letters only
     */
    public String getSurname() {
        String[] parts = getFullName().trim().split("\\s+");
        return parts[parts.length - 1].replaceAll("[^A-Za-z]", "");
    }
}
