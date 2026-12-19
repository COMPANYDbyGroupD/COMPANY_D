package com.companyd.feedback.model;

/**
 * Faculty administrator: manages modules, sessions, questions and reports.
 * Branch: feature/d1-domain-model (Galabada)
 */
public class Administrator extends User {

    public Administrator(String username, String fullName, String email) {
        super(username, fullName, email);
    }

    @Override
    public Role getRole() {
        return Role.ADMIN;
    }

    @Override
    public String getHomePage() {
        return "/admin.html";
    }
}
