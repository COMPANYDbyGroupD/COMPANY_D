package com.companyd.feedback.web;

import com.companyd.feedback.model.Role;
import com.companyd.feedback.model.User;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.HashMap;

/**
 * Sends the web pages, CSS and JavaScript from src/main/resources/static.
 * The admin, dean and lecturer pages are only sent to the right logged-in user;
 * everyone else goes to the login page.
 * Branch: feature/d1-student-ui (Gehara)
 */
public class StaticFileServlet extends HttpServlet {

    private final HashMap<String, String> types = new HashMap<String, String>();
    private final HashMap<String, Role> protectedPages = new HashMap<String, Role>();

    public StaticFileServlet() {
        types.put("html", "text/html;charset=UTF-8");
        types.put("css", "text/css;charset=UTF-8");
        types.put("js", "text/javascript;charset=UTF-8");
        types.put("png", "image/png");
        types.put("svg", "image/svg+xml");
        types.put("ico", "image/x-icon");
        protectedPages.put("/admin.html", Role.ADMIN);
        protectedPages.put("/dean.html", Role.DEAN);
        protectedPages.put("/lecturer.html", Role.LIC);
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String path = req.getRequestURI();
        if (path.equals("/")) {
            path = "/index.html";
        }
        // Stop requests like /../config.properties from leaving the static folder.
        if (path.contains("..") || path.contains("\\")) {
            resp.sendError(400);
            return;
        }
        Role needed = protectedPages.get(path);
        if (needed != null) {
            User user = StaffServlet.currentUser(req);
            if (user == null || user.getRole() != needed) {
                resp.sendRedirect("/login.html");
                return;
            }
        }
        InputStream in = StaticFileServlet.class.getResourceAsStream("/static" + path);
        if (in == null) {
            resp.sendError(404);
            return;
        }
        String extension = path.substring(path.lastIndexOf('.') + 1);
        String type = types.get(extension);
        resp.setContentType(type == null ? "application/octet-stream" : type);
        if (needed != null || extension.equals("html")) {
            resp.setHeader("Cache-Control", "no-store");
        }
        try (InputStream file = in; OutputStream out = resp.getOutputStream()) {
            byte[] buffer = new byte[8192];
            int read;
            while ((read = file.read(buffer)) != -1) {
                out.write(buffer, 0, read);
            }
        }
    }
}
