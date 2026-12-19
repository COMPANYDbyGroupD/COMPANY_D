package com.companyd.feedback.service;

import com.companyd.feedback.exception.DuplicateRecordException;
import com.companyd.feedback.exception.NotFoundException;
import com.companyd.feedback.exception.ValidationException;
import com.companyd.feedback.model.CourseModule;
import com.companyd.feedback.model.LecturerInCharge;
import com.companyd.feedback.model.Semester;
import com.companyd.feedback.model.User;
import com.companyd.feedback.repository.ModuleRepository;
import com.companyd.feedback.repository.SemesterRepository;
import com.companyd.feedback.repository.UserRepository;
import com.companyd.feedback.security.PasswordHasher;
import java.time.LocalDate;
import java.util.ArrayList;

/**
 * Manages modules, semesters and lecturers (FR7).
 * Branch: feature/d2-admin-management (Sithum)
 */
public class ModuleService {

    private final ModuleRepository modules;
    private final SemesterRepository semesters;
    private final UserRepository users;
    private final AuditService audit;

    public ModuleService(ModuleRepository modules, SemesterRepository semesters, UserRepository users,
                         AuditService audit) {
        this.modules = modules;
        this.semesters = semesters;
        this.users = users;
        this.audit = audit;
    }

    // ---------- Modules ----------

    public ArrayList<CourseModule> modules() {
        return modules.findAll();
    }

    public CourseModule module(String code) throws NotFoundException {
        CourseModule m = code == null ? null : modules.findByCode(code.trim().toUpperCase());
        if (m == null) {
            throw new NotFoundException("Module " + code + " was not found.");
        }
        return m;
    }

    public CourseModule addModule(String code, String name, int level, String actor)
            throws ValidationException, DuplicateRecordException {
        CourseModule m;
        try {
            m = new CourseModule(code, name, level);
        } catch (IllegalArgumentException e) {
            throw new ValidationException(e.getMessage());
        }
        if (modules.findByCode(m.getCode()) != null) {
            throw new DuplicateRecordException("Module " + m.getCode() + " already exists.");
        }
        modules.insert(m);
        audit.log(actor, "MODULE", m.getCode(), "CREATED", null, null, m.getName());
        return m;
    }

    public CourseModule updateModule(String code, String name, int level, String actor)
            throws NotFoundException, ValidationException {
        CourseModule m = module(code);
        try {
            m.setName(name);
            m.setLevel(level);
        } catch (IllegalArgumentException e) {
            throw new ValidationException(e.getMessage());
        }
        modules.update(m);
        audit.log(actor, "MODULE", m.getCode(), "UPDATED", null, null, m.getName());
        return m;
    }

    // ---------- Semesters ----------

    public ArrayList<Semester> semesters() {
        return semesters.findAll();
    }

    public Semester semester(long id) throws NotFoundException {
        Semester s = semesters.findById(id);
        if (s == null) {
            throw new NotFoundException("Semester " + id + " was not found.");
        }
        return s;
    }

    public Semester addSemester(String name, LocalDate start, LocalDate end, String actor) throws ValidationException {
        Semester s;
        try {
            s = new Semester(name, start, end);
        } catch (IllegalArgumentException e) {
            throw new ValidationException(e.getMessage());
        }
        semesters.insert(s);
        audit.log(actor, "SEMESTER", String.valueOf(s.getId()), "CREATED", null, null, s.getName());
        return s;
    }

    // ---------- Lecturers ----------

    public ArrayList<LecturerInCharge> lecturers() {
        return users.findAllLecturers();
    }

    public LecturerInCharge lecturer(long id) throws NotFoundException {
        User u = users.findById(id);
        if (!(u instanceof LecturerInCharge)) {
            throw new NotFoundException("Lecturer " + id + " was not found.");
        }
        return (LecturerInCharge) u;
    }

    /**
     * Adds a lecturer. With a password the lecturer can log in to the LIC portal;
     * without one the lecturer only receives emails.
     */
    public LecturerInCharge addLecturer(String username, String fullName, String email, String department,
                                        String password, String actor)
            throws ValidationException, DuplicateRecordException {
        LecturerInCharge lic;
        try {
            lic = new LecturerInCharge(username, fullName, email, department);
        } catch (IllegalArgumentException e) {
            throw new ValidationException(e.getMessage());
        }
        if (users.findByUsername(lic.getUsername()) != null) {
            throw new DuplicateRecordException("Username " + lic.getUsername() + " is already taken.");
        }
        if (password == null || password.isEmpty()) {
            lic.setPasswordHash(PasswordHasher.hash(java.util.UUID.randomUUID().toString()));
            lic.setActive(false); // no portal login
        } else {
            String problem = PasswordHasher.checkStrength(password);
            if (problem != null) {
                throw new ValidationException(problem);
            }
            lic.setPasswordHash(PasswordHasher.hash(password));
        }
        users.save(lic);
        audit.log(actor, "LECTURER", String.valueOf(lic.getId()), "CREATED", null, null, lic.getFullName());
        return lic;
    }

    public LecturerInCharge updateLecturer(long id, String fullName, String email, String department, String actor)
            throws NotFoundException, ValidationException {
        LecturerInCharge lic = lecturer(id);
        try {
            lic.setFullName(fullName);
            lic.setEmail(email);
            lic.setDepartment(department);
        } catch (IllegalArgumentException e) {
            throw new ValidationException(e.getMessage());
        }
        users.save(lic);
        audit.log(actor, "LECTURER", String.valueOf(id), "UPDATED", null, null, lic.getFullName());
        return lic;
    }
}
