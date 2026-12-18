package com.companyd.studentfeedback.controller;

import com.companyd.studentfeedback.dto.Dtos.ReportDto;
import com.companyd.studentfeedback.dto.Requests.ApproveRequest;
import com.companyd.studentfeedback.dto.Requests.RejectRequest;
import com.companyd.studentfeedback.model.ReportStatus;
import com.companyd.studentfeedback.service.ApprovalService;
import com.companyd.studentfeedback.service.ReportService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;
import java.util.List;

/** Dean API: list reports, approve ticked reports, reject with comment (FR16, FR17). */
@RestController
@RequestMapping("/api/dean/reports")
public class DeanController {

    private final ReportService reports;
    private final ApprovalService approvals;

    /**
     * Creates the controller.
     *
     * @param reports   report service
     * @param approvals approval service
     */
    public DeanController(ReportService reports, ApprovalService approvals) {
        this.reports = reports;
        this.approvals = approvals;
    }

    /**
     * Lists reports, by default those pending approval.
     *
     * @param status PENDING_APPROVAL, APPROVED, REJECTED or ALL
     * @return reports
     */
    @GetMapping
    public List<ReportDto> list(@RequestParam(defaultValue = "PENDING_APPROVAL") String status) {
        var list = "ALL".equalsIgnoreCase(status) ? reports.all().stream()
                .filter(r -> r.getStatus() != ReportStatus.DRAFT).toList()
                : reports.byStatus(ReportStatus.valueOf(status.toUpperCase()));
        return list.stream().map(ReportDto::from).toList();
    }

    /**
     * Approves the ticked reports.
     *
     * @param r report IDs
     * @param p current user
     * @return approved reports
     */
    @PostMapping("/approve")
    public List<ReportDto> approve(@Valid @RequestBody ApproveRequest r, Principal p) {
        return approvals.approveAll(r.reportIds(), p.getName()).stream().map(ReportDto::from).toList();
    }

    /**
     * Rejects a report.
     *
     * @param id report ID
     * @param r  comment
     * @param p  current user
     * @return rejected report
     */
    @PostMapping("/{id}/reject")
    public ReportDto reject(@PathVariable Long id, @Valid @RequestBody RejectRequest r, Principal p) {
        return ReportDto.from(approvals.reject(id, p.getName(), r.comment()));
    }
}
