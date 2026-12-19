package com.companyd.feedback.web;

import com.companyd.feedback.exception.FeedbackException;
import com.companyd.feedback.exception.ValidationException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Parent class of all our API servlets (inheritance).
 * doGet and doPost always work the same way (Template Method):
 * 1. checkAccess() - StaffServlet overrides it to check the login,
 * 2. handleGet() / handlePost() - each servlet overrides these,
 * 3. any FeedbackException becomes a JSON error with the right status code,
 *    so a mistake never crashes the server.
 * Branch: feature/d1-student-controller (Senarathna)
 */
public abstract class BaseServlet extends HttpServlet {

    private static final Logger LOG = Logger.getLogger(BaseServlet.class.getName());

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        run(req, resp, false);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        run(req, resp, true);
    }

    private void run(HttpServletRequest req, HttpServletResponse resp, boolean post) throws IOException {
        req.setCharacterEncoding("UTF-8");
        try {
            checkAccess(req);
            if (post) {
                handlePost(req, resp);
            } else {
                handleGet(req, resp);
            }
        } catch (FeedbackException e) {
            sendError(resp, e);
        } catch (IllegalArgumentException e) {
            sendMessage(resp, 400, e.getMessage());
        } catch (Exception e) {
            LOG.log(Level.SEVERE, "Unexpected error on " + req.getRequestURI(), e);
            sendMessage(resp, 500, "Something went wrong on the server. Please try again.");
        }
    }

    /** Does nothing here. StaffServlet overrides it to check the login. */
    protected void checkAccess(HttpServletRequest req) throws FeedbackException {
    }

    /** Subclasses override this for GET requests. */
    protected void handleGet(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        sendMessage(resp, 405, "GET is not supported here.");
    }

    /** Subclasses override this for POST requests. */
    protected void handlePost(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        sendMessage(resp, 405, "POST is not supported here.");
    }

    // ---------- Sending answers ----------

    protected void sendJson(HttpServletResponse resp, int status, Object json) throws IOException {
        resp.setStatus(status);
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");
        resp.setHeader("Cache-Control", "no-store");
        resp.getWriter().write(json.toString());
    }

    protected void sendJson(HttpServletResponse resp, Object json) throws IOException {
        sendJson(resp, 200, json);
    }

    protected void sendMessage(HttpServletResponse resp, int status, String message) throws IOException {
        sendJson(resp, status, new JsonObject().put("message", message));
    }

    protected void sendError(HttpServletResponse resp, FeedbackException e) throws IOException {
        JsonObject json = new JsonObject().put("message", e.getMessage());
        if (e instanceof ValidationException) {
            JsonObject fields = new JsonObject();
            HashMap<String, String> errors = ((ValidationException) e).getFieldErrors();
            for (String field : errors.keySet()) {
                fields.put(field, errors.get(field));
            }
            json.putJson("fieldErrors", fields);
        }
        sendJson(resp, e.getStatus(), json);
    }

    // ---------- Reading the request ----------

    /** The parts of the address after a prefix: "/api/admin/sessions/5/close" gives [sessions, 5, close]. */
    protected String[] pathParts(HttpServletRequest req, String prefix) {
        String uri = req.getRequestURI();
        String rest = uri.startsWith(prefix) ? uri.substring(prefix.length()) : "";
        ArrayList<String> parts = new ArrayList<String>();
        for (String part : rest.split("/")) {
            if (!part.isEmpty()) {
                parts.add(part);
            }
        }
        return parts.toArray(new String[0]);
    }

    protected String text(HttpServletRequest req, String name) {
        String value = req.getParameter(name);
        return value == null ? "" : value.trim();
    }

    protected long number(HttpServletRequest req, String name) {
        try {
            return Long.parseLong(text(req, name));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("'" + name + "' must be a number.");
        }
    }

    protected LocalDate date(HttpServletRequest req, String name) {
        try {
            return LocalDate.parse(text(req, name));
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("'" + name + "' must be a date like 2026-12-31.");
        }
    }

    protected boolean flag(HttpServletRequest req, String name) {
        return "true".equalsIgnoreCase(text(req, name));
    }

    /** All values of a repeated field as numbers, for example reportIds=3&reportIds=4. */
    protected ArrayList<Long> numbers(HttpServletRequest req, String name) {
        ArrayList<Long> list = new ArrayList<Long>();
        String[] values = req.getParameterValues(name);
        if (values != null) {
            for (String v : values) {
                if (!v.trim().isEmpty()) {
                    list.add(Long.parseLong(v.trim()));
                }
            }
        }
        return list;
    }

    /** All values of a repeated text field. */
    protected ArrayList<String> texts(HttpServletRequest req, String name) {
        ArrayList<String> list = new ArrayList<String>();
        String[] values = req.getParameterValues(name);
        if (values != null) {
            for (String v : values) {
                if (!v.trim().isEmpty()) {
                    list.add(v.trim());
                }
            }
        }
        return list;
    }

    protected long parseId(String part) {
        try {
            return Long.parseLong(part);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("'" + part + "' is not a valid id.");
        }
    }
}
