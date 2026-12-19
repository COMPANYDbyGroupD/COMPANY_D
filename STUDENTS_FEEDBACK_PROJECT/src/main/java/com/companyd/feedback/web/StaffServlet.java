package com.companyd.feedback.web;

import com.companyd.feedback.exception.AccessDeniedException;
import com.companyd.feedback.exception.FeedbackException;
import com.companyd.feedback.exception.NotLoggedInException;
import com.companyd.feedback.model.Role;
import com.companyd.feedback.model.User;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

/**
 * Parent class of every servlet that needs a staff login (role-based access, FR17, FR23).
 * Subclasses only say which role they need.
 * Branch: feature/d2-staff-security (Bandara)
 */
public abstract class StaffServlet extends BaseServlet {

    /** Name of the login in the web session. */
    public static final String USER = "user";

    /** The role that may use this servlet, or null for any logged-in staff member. */
    protected abstract Role requiredRole();

    @Override
    protected void checkAccess(HttpServletRequest req) throws FeedbackException {
        User user = currentUser(req);
        if (user == null) {
            throw new NotLoggedInException();
        }
        Role needed = requiredRole();
        if (needed != null && user.getRole() != needed) {
            throw new AccessDeniedException("This page is only for the " + needed + " role.");
        }
    }

    /** The logged-in user, or null. */
    public static User currentUser(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        if (session == null) {
            return null;
        }
        return (User) session.getAttribute(USER);
    }
}
