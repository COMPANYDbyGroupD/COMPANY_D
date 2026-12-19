package com.companyd.feedback.model;

/**
 * Lecturer in Charge (LIC) of a module. Receives the approved report by email.
 * Branch: feature/d1-domain-model (Galabada)
 */
public class LecturerInCharge extends User {

    private String department;

    public LecturerInCharge(String username, String fullName, String email, String department) {
        super(username, fullName, email);
        this.department = department;
    }

    @Override
    public Role getRole() {
        return Role.LIC;
    }

    @Override
    public String getHomePage() {
        return "/lecturer.html";
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    /** Last word of the name without titles, used in report file names. "Dr. Nimal Perera" gives "Perera". */
    public String getSurname() {
        String[] parts = getFullName().split(" ");
        String last = parts[parts.length - 1];
        return last.replaceAll("[^A-Za-z]", "");
    }
}
