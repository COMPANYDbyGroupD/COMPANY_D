package com.companyd.studentfeedback.controller;

import com.companyd.studentfeedback.dto.Dtos.FormDto;
import com.companyd.studentfeedback.dto.SubmissionRequest;
import com.companyd.studentfeedback.model.FeedbackSession;
import com.companyd.studentfeedback.service.FeedbackService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * Public student API (FR1 to FR6). No login, no cookies, nothing about the
 * student is read or logged here.
 */
@RestController
@RequestMapping("/api/feedback/sessions")
public class FeedbackController {

    private final FeedbackService feedback;

    /**
     * Creates the controller.
     *
     * @param feedback feedback service
     */
    public FeedbackController(FeedbackService feedback) {
        this.feedback = feedback;
    }

    /**
     * Loads the form for a session link.
     *
     * @param token token from the link or QR code
     * @return module details and questions
     */
    @GetMapping("/{token}")
    public FormDto form(@PathVariable String token) {
        FeedbackSession s = feedback.sessionForToken(token);
        return FormDto.from(s, feedback.isOpen(s));
    }

    /**
     * Submits feedback.
     *
     * @param token   session token
     * @param request access code and answers
     * @return confirmation message
     */
    @PostMapping("/{token}")
    public Map<String, String> submit(@PathVariable String token, @Valid @RequestBody SubmissionRequest request) {
        feedback.submit(token, request.accessCode(), request.answers());
        return Map.of("message", "Thank you. Your feedback has been recorded anonymously.");
    }
}
