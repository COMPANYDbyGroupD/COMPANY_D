package com.companyd.studentfeedback.controller;

import com.companyd.studentfeedback.dto.Dtos.LecturerDto;
import com.companyd.studentfeedback.dto.Dtos.ModuleDto;
import com.companyd.studentfeedback.dto.Dtos.QuestionDto;
import com.companyd.studentfeedback.dto.Dtos.SemesterDto;
import com.companyd.studentfeedback.dto.Requests.LecturerRequest;
import com.companyd.studentfeedback.dto.Requests.ModuleRequest;
import com.companyd.studentfeedback.dto.Requests.QuestionRequest;
import com.companyd.studentfeedback.dto.Requests.SemesterRequest;
import com.companyd.studentfeedback.service.LecturerService;
import com.companyd.studentfeedback.service.ModuleService;
import com.companyd.studentfeedback.service.QuestionService;
import com.companyd.studentfeedback.service.SemesterService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;
import java.util.List;

/** Administrator set-up API: modules, lecturers, semesters and questions (FR7, FR8). */
@RestController
@RequestMapping("/api/admin")
public class AdminSetupController {

    private final ModuleService modules;
    private final LecturerService lecturers;
    private final SemesterService semesters;
    private final QuestionService questions;

    /**
     * Creates the controller.
     *
     * @param modules   module service
     * @param lecturers lecturer service
     * @param semesters semester service
     * @param questions question service
     */
    public AdminSetupController(ModuleService modules, LecturerService lecturers, SemesterService semesters,
                                QuestionService questions) {
        this.modules = modules;
        this.lecturers = lecturers;
        this.semesters = semesters;
        this.questions = questions;
    }

    /**
     * Lists modules.
     *
     * @return modules
     */
    @GetMapping("/modules")
    public List<ModuleDto> modules() {
        return modules.all().stream().map(ModuleDto::from).toList();
    }

    /**
     * Adds a module.
     *
     * @param r form
     * @param p current user
     * @return saved module
     */
    @PostMapping("/modules")
    @ResponseStatus(HttpStatus.CREATED)
    public ModuleDto addModule(@Valid @RequestBody ModuleRequest r, Principal p) {
        return ModuleDto.from(modules.create(r.code(), r.name(), r.level(), p.getName()));
    }

    /**
     * Edits a module.
     *
     * @param code module code
     * @param r    form
     * @param p    current user
     * @return updated module
     */
    @PutMapping("/modules/{code}")
    public ModuleDto editModule(@PathVariable String code, @Valid @RequestBody ModuleRequest r, Principal p) {
        return ModuleDto.from(modules.update(code, r.name(), r.level(), p.getName()));
    }

    /**
     * Lists lecturers.
     *
     * @return lecturers
     */
    @GetMapping("/lecturers")
    public List<LecturerDto> lecturers() {
        return lecturers.all().stream().map(LecturerDto::from).toList();
    }

    /**
     * Adds a lecturer.
     *
     * @param r form
     * @param p current user
     * @return saved lecturer
     */
    @PostMapping("/lecturers")
    @ResponseStatus(HttpStatus.CREATED)
    public LecturerDto addLecturer(@Valid @RequestBody LecturerRequest r, Principal p) {
        return LecturerDto.from(lecturers.create(r.username(), r.fullName(), r.email(), r.department(),
                r.password(), p.getName()));
    }

    /**
     * Edits a lecturer.
     *
     * @param id lecturer ID
     * @param r  form
     * @param p  current user
     * @return updated lecturer
     */
    @PutMapping("/lecturers/{id}")
    public LecturerDto editLecturer(@PathVariable Long id, @Valid @RequestBody LecturerRequest r, Principal p) {
        return LecturerDto.from(lecturers.update(id, r.fullName(), r.email(), r.department(), p.getName()));
    }

    /**
     * Lists semesters.
     *
     * @return semesters
     */
    @GetMapping("/semesters")
    public List<SemesterDto> semesters() {
        return semesters.all().stream().map(SemesterDto::from).toList();
    }

    /**
     * Adds a semester.
     *
     * @param r form
     * @param p current user
     * @return saved semester
     */
    @PostMapping("/semesters")
    @ResponseStatus(HttpStatus.CREATED)
    public SemesterDto addSemester(@Valid @RequestBody SemesterRequest r, Principal p) {
        return SemesterDto.from(semesters.create(r.name(), r.startDate(), r.endDate(), p.getName()));
    }

    /**
     * Lists all questions.
     *
     * @return questions
     */
    @GetMapping("/questions")
    public List<QuestionDto> questions() {
        return questions.all().stream().map(QuestionDto::from).toList();
    }

    /**
     * Adds a question.
     *
     * @param r form
     * @param p current user
     * @return saved question
     */
    @PostMapping("/questions")
    @ResponseStatus(HttpStatus.CREATED)
    public QuestionDto addQuestion(@Valid @RequestBody QuestionRequest r, Principal p) {
        return QuestionDto.from(questions.create(r.type(), r.prompt(), r.section(), r.mandatory(),
                r.displayOrder(), r.options(), p.getName()));
    }

    /**
     * Edits a question.
     *
     * @param id question ID
     * @param r  form
     * @param p  current user
     * @return updated question
     */
    @PutMapping("/questions/{id}")
    public QuestionDto editQuestion(@PathVariable Long id, @Valid @RequestBody QuestionRequest r, Principal p) {
        return QuestionDto.from(questions.update(id, r.prompt(), r.section(), r.mandatory(), r.displayOrder(),
                r.options(), p.getName()));
    }

    /**
     * Activates or deactivates a question.
     *
     * @param id     question ID
     * @param active new state
     * @param p      current user
     * @return updated question
     */
    @PatchMapping("/questions/{id}/active")
    public QuestionDto setActive(@PathVariable Long id, @RequestParam boolean active, Principal p) {
        return QuestionDto.from(questions.setActive(id, active, p.getName()));
    }
}
