package com.companyd.studentfeedback.service;

import com.companyd.studentfeedback.exception.DuplicateResourceException;
import com.companyd.studentfeedback.exception.ResourceNotFoundException;
import com.companyd.studentfeedback.model.CourseModule;
import com.companyd.studentfeedback.repository.ModuleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;

/** Manages course modules (FR7). */
@Service
public class ModuleService {

    private final ModuleRepository repository;
    private final AuditLogService audit;

    /**
     * Creates the service.
     *
     * @param repository module repository
     * @param audit      audit log
     */
    public ModuleService(ModuleRepository repository, AuditLogService audit) {
        this.repository = repository;
        this.audit = audit;
    }

    /**
     * Adds a module.
     *
     * @param code  module code
     * @param name  title
     * @param level year level
     * @param actor staff username
     * @return saved module
     * @throws DuplicateResourceException if the code exists
     */
    @Transactional
    public CourseModule create(String code, String name, int level, String actor) {
        CourseModule module = new CourseModule(code, name, level);
        if (repository.existsById(module.getCode())) {
            throw new DuplicateResourceException("Module " + module.getCode() + " already exists.");
        }
        CourseModule saved = repository.save(module);
        audit.record("MODULE", saved.getCode(), "CREATED", null, null, actor, saved.getName());
        return saved;
    }

    /**
     * Updates a module's title and level.
     *
     * @param code  module code
     * @param name  new title
     * @param level new level
     * @param actor staff username
     * @return updated module
     */
    @Transactional
    public CourseModule update(String code, String name, int level, String actor) {
        CourseModule module = get(code);
        module.setName(name);
        module.setLevel(level);
        audit.record("MODULE", code, "UPDATED", null, null, actor, name);
        return module;
    }

    /**
     * Finds a module.
     *
     * @param code module code
     * @return the module
     */
    @Transactional(readOnly = true)
    public CourseModule get(String code) {
        return repository.findById(code == null ? "" : code.trim().toUpperCase())
                .orElseThrow(() -> new ResourceNotFoundException("Module", code));
    }

    /**
     * All modules by code.
     *
     * @return modules
     */
    @Transactional(readOnly = true)
    public List<CourseModule> all() {
        return repository.findAll().stream().sorted(Comparator.comparing(CourseModule::getCode)).toList();
    }
}
