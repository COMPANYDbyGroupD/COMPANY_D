package com.companyd.feedback.model;

/**
 * The Dean approves or rejects reports before they are emailed.
 * Branch: feature/d1-domain-model (Galabada)
 */
public class Dean extends User {

    public Dean(String username, String fullName, String email) {
        super(username, fullName, email);
    }

    @Override
    public Role getRole() {
        return Role.DEAN;
    }

    @Override
    public String getHomePage() {
        return "/dean.html";
    }
}
