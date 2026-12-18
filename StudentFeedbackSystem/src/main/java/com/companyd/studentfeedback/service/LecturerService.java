package com.companyd.studentfeedback.service;

import com.companyd.studentfeedback.exception.DuplicateResourceException;
import com.companyd.studentfeedback.exception.ResourceNotFoundException;
import com.companyd.studentfeedback.model.LecturerInCharge;
import com.companyd.studentfeedback.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Manages Lecturers in Charge and their email addresses (FR7). */
@Service
public class LecturerService {

    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final AuditLogService audit;

    /**
     * Creates the service.
     *
     * @param users   user repository
     * @param encoder BCrypt encoder
     * @param audit   audit log
     */
    public LecturerService(UserRepository users, PasswordEncoder encoder, AuditLogService audit) {
        this.users = users;
        this.encoder = encoder;
        this.audit = audit;
    }

    /**
     * Adds a lecturer.
     *
     * @param username   login name
     * @param fullName   name
     * @param email      address for reports
     * @param department department, may be null
     * @param password   optional portal password (hashed before saving), may be blank
     * @param actor      staff username
     * @return saved lecturer
     */
    @Transactional
    public LecturerInCharge create(String username, String fullName, String email, String department,
                                   String password, String actor) {
        LecturerInCharge lic = new LecturerInCharge(username, fullName, email, department);
        if (users.existsByUsername(lic.getUsername())) {
            throw new DuplicateResourceException("Username " + lic.getUsername() + " is already taken.");
        }
        if (password != null && !password.isBlank()) {
            lic.setPasswordHash(encoder.encode(password));
        }
        LecturerInCharge saved = users.save(lic);
        audit.record("LECTURER", saved.getId(), "CREATED", null, null, actor, saved.getFullName());
        return saved;
    }

    /**
     * Updates name, email and department.
     *
     * @param id         lecturer ID
     * @param fullName   name
     * @param email      address
     * @param department department
     * @param actor      staff username
     * @return updated lecturer
     */
    @Transactional
    public LecturerInCharge update(Long id, String fullName, String email, String department, String actor) {
        LecturerInCharge lic = get(id);
        lic.setFullName(fullName);
        lic.setEmail(email);
        lic.setDepartment(department);
        audit.record("LECTURER", id, "UPDATED", null, null, actor, fullName);
        return lic;
    }

    /**
     * Finds a lecturer.
     *
     * @param id lecturer ID
     * @return lecturer
     */
    @Transactional(readOnly = true)
    public LecturerInCharge get(Long id) {
        return users.findLecturerById(id).orElseThrow(() -> new ResourceNotFoundException("Lecturer", id));
    }

    /**
     * All lecturers.
     *
     * @return lecturers by name
     */
    @Transactional(readOnly = true)
    public List<LecturerInCharge> all() {
        return users.findAllLecturers();
    }
}
