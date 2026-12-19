package com.companyd.feedback.model;

/**
 * A staff member who can log in. Students never log in, so they are not users.
 * Abstract class: Administrator, Dean and LecturerInCharge extend it (inheritance).
 * Branch: feature/d1-domain-model (Galabada)
 */
public abstract class User {

    private long id;
    private String username;
    private String passwordHash;
    private String fullName;
    private String email;
    private boolean active = true;

    protected User(String username, String fullName, String email) {
        setUsername(username);
        setFullName(fullName);
        setEmail(email);
    }

    /** Each subclass says which role it has (polymorphism). */
    public abstract Role getRole();

    /** The page this user sees after logging in. */
    public abstract String getHomePage();

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        if (username == null || username.trim().length() < 3) {
            throw new IllegalArgumentException("Username must have at least 3 characters");
        }
        this.username = username.trim();
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        if (fullName == null || fullName.trim().isEmpty()) {
            throw new IllegalArgumentException("Full name is required");
        }
        this.fullName = fullName.trim();
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        if (email == null || !email.contains("@") || email.startsWith("@") || email.endsWith("@")) {
            throw new IllegalArgumentException("A valid email address is required");
        }
        this.email = email.trim();
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    @Override
    public String toString() {
        return fullName + " (" + getRole() + ")";
    }
}
