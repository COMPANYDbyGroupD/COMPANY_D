package com.companyd.studentfeedback.controller;

import com.companyd.studentfeedback.dto.Dtos.ReportDto;
import com.companyd.studentfeedback.exception.ResourceNotFoundException;
import com.companyd.studentfeedback.model.Report;
import com.companyd.studentfeedback.model.ReportStatus;
import com.companyd.studentfeedback.model.User;
import com.companyd.studentfeedback.repository.UserRepository;
import com.companyd.studentfeedback.service.ReportService;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.nio.file.Files;
import java.nio.file.Path;
import java.security.Principal;
import java.util.List;

/**
 * Serves report files. Admin and Dean may open any report; an LIC only their
 * own approved reports (FR23).
 */
@RestController
public class ReportFileController {

    private final ReportService reports;
    private final UserRepository users;

    /**
     * Creates the controller.
     *
     * @param reports report service
     * @param users   user repository
     */
    public ReportFileController(ReportService reports, UserRepository users) {
        this.reports = reports;
        this.users = users;
    }

    /**
     * Approved reports of the logged-in LIC.
     *
     * @param p current user
     * @return reports
     */
    @GetMapping("/api/lic/reports")
    public List<ReportDto> myReports(Principal p) {
        User u = user(p);
        return reports.approvedFor(u.getId()).stream().map(ReportDto::from).toList();
    }

    /**
     * Opens a report PDF in the browser.
     *
     * @param id report ID
     * @param p  current user
     * @return the PDF
     */
    @GetMapping("/api/reports/{id}/pdf")
    public ResponseEntity<Resource> pdf(@PathVariable Long id, Principal p) {
        return file(id, p, "pdf", MediaType.APPLICATION_PDF);
    }

    /**
     * Opens the HTML version of a report.
     *
     * @param id report ID
     * @param p  current user
     * @return the HTML page
     */
    @GetMapping("/api/reports/{id}/html")
    public ResponseEntity<Resource> html(@PathVariable Long id, Principal p) {
        return file(id, p, "html", MediaType.TEXT_HTML);
    }

    private ResponseEntity<Resource> file(Long id, Principal p, String ext, MediaType type) {
        Report report = reports.get(id);
        User u = user(p);
        switch (u.getRole()) {
            case ADMIN, DEAN -> {
                // full access
            }
            case LIC -> {
                if (report.getStatus() != ReportStatus.APPROVED
                        || !report.getSession().getLecturer().getId().equals(u.getId())) {
                    throw new AccessDeniedException("Not your approved report");
                }
            }
        }
        if (report.getFilePath() == null) {
            throw new ResourceNotFoundException("Report file", id);
        }
        Path path = Path.of(report.getFilePath().replaceAll("\\.pdf$", "." + ext));
        if (!Files.exists(path)) {
            throw new ResourceNotFoundException("Report file", path.getFileName());
        }
        return ResponseEntity.ok()
                .contentType(type)
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + path.getFileName() + "\"")
                .body(new FileSystemResource(path));
    }

    private User user(Principal p) {
        return users.findByUsername(p.getName()).orElseThrow(() -> new ResourceNotFoundException("User", p.getName()));
    }
}
