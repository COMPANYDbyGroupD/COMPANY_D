package com.companyd.studentfeedback.service;

import com.companyd.studentfeedback.exception.DuplicateResourceException;
import com.companyd.studentfeedback.exception.ResourceNotFoundException;
import com.companyd.studentfeedback.model.Semester;
import com.companyd.studentfeedback.repository.SemesterRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

/** Manages semesters (FR7). */
@Service
public class SemesterService {

    private final SemesterRepository repository;
    private final AuditLogService audit;

    /**
     * Creates the service.
     *
     * @param repository semester repository
     * @param audit      audit log
     */
    public SemesterService(SemesterRepository repository, AuditLogService audit) {
        this.repository = repository;
        this.audit = audit;
    }

    /**
     * Adds a semester.
     *
     * @param name  label
     * @param start first day
     * @param end   last day
     * @param actor staff username
     * @return saved semester
     */
    @Transactional
    public Semester create(String name, LocalDate start, LocalDate end, String actor) {
        Semester semester = new Semester(name, start, end);
        if (repository.existsByName(semester.getName())) {
            throw new DuplicateResourceException("Semester " + semester.getName() + " already exists.");
        }
        Semester saved = repository.save(semester);
        audit.record("SEMESTER", saved.getId(), "CREATED", null, null, actor, saved.getName());
        return saved;
    }

    /**
     * Finds a semester.
     *
     * @param id semester ID
     * @return semester
     */
    @Transactional(readOnly = true)
    public Semester get(Long id) {
        return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Semester", id));
    }

    /**
     * All semesters, newest first.
     *
     * @return semesters
     */
    @Transactional(readOnly = true)
    public List<Semester> all() {
        return repository.findAll().stream()
                .sorted(Comparator.comparing(Semester::getStartDate).reversed()).toList();
    }
}
