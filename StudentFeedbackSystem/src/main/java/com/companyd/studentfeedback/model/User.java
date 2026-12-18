package com.companyd.studentfeedback.model;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.Table;

import java.util.regex.Pattern;

/**
 * Abstract staff user (inheritance and abstraction, brief 7.1).
 *
 * <p>Concrete subclasses are {@link Administrator}, {@link Dean} and
 * {@link LecturerInCharge}. All are stored in one {@code users} table and told
 * apart by the {@code role} discriminator column.</p>
 */
@Entity
@Table(name = "users")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "role")
public abstract class User {

    private static final Pattern EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 60)
    private String username;

    /** BCrypt hash (salted). Never the plain password (FR24). May be null for an LIC without login. */
    @Column(name = "password_hash", length = 100)
    private String passwordHash;

    @Column(name = "full_name", nullable = false, length = 120)
    private String fullName;

    @Column(nullable = false, length = 120)
    private String email;

    @Column(nullable = false)
    private boolean active = true;

    /** Required by JPA. */
    protected User() {
    }

    /**
     * Creates a user.
     *
     * @param username login name
     * @param fullName display name
     * @param email    contact address
     */
    protected User(String username, String fullName, String email) {
        setUsername(username);
        setFullName(fullName);
        setEmail(email);
    }

    /**
     * Returns the role of this user; each subclass answers differently (polymorphism).
     *
     * @return the user's role
     */
    public abstract Role getRole();

    /**
     * Whether this user may sign in to the staff area.
     *
     * @return true when the account is active and has a password
     */
    public boolean canLogin() {
        return active && passwordHash != null;
    }

    public Long getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    /**
     * Sets the login name.
     *
     * @param username non-blank login name
     */
    public void setUsername(String username) {
        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("Username is required");
        }
        this.username = username.trim().toLowerCase();
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    /**
     * Stores an already-hashed password. Plain passwords must never reach this method.
     *
     * @param passwordHash BCrypt hash
     */
    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public String getFullName() {
        return fullName;
    }

    /**
     * Sets the display name.
     *
     * @param fullName non-blank name
     */
    public void setFullName(String fullName) {
        if (fullName == null || fullName.isBlank()) {
            throw new IllegalArgumentException("Full name is required");
        }
        this.fullName = fullName.trim();
    }

    public String getEmail() {
        return email;
    }

    /**
     * Sets and validates the email address.
     *
     * @param email address in a valid format
     */
    public void setEmail(String email) {
        if (email == null || !EMAIL.matcher(email.trim()).matches()) {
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
}
