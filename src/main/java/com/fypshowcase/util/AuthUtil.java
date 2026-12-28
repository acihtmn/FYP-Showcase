package com.fypshowcase.util;

import java.io.IOException;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import com.fypshowcase.model.User;

/**
 * Small helpers shared by the servlets: logged-in user, role checks,
 * flash messages (message kept in session across one redirect) and number parsing.
 */
public final class AuthUtil {

    public static final String ROLE_STUDENT = "STUDENT";
    public static final String ROLE_LECTURER = "LECTURER";

    private static final String[] MESSAGE_KEYS = { "successMessage", "errorMessage" };

    private AuthUtil() {
    }

    /** Returns the logged-in user, or null for a guest. */
    public static User getLoggedUser(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return null;
        }
        return (User) session.getAttribute("loggedUser");
    }

    public static boolean isStudent(User user) {
        return user != null && ROLE_STUDENT.equals(user.getRole());
    }

    public static boolean isLecturer(User user) {
        return user != null && ROLE_LECTURER.equals(user.getRole());
    }

    /** Keeps a message in the session so it survives a redirect. */
    public static void setFlash(HttpServletRequest request, String key, String message) {
        request.getSession().setAttribute(key, message);
    }

    /** Moves any flash message from the session into the request (call at the start of every GET). */
    public static void moveFlashToRequest(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return;
        }
        for (String key : MESSAGE_KEYS) {
            Object message = session.getAttribute(key);
            if (message != null) {
                request.setAttribute(key, message);
                session.removeAttribute(key);
            }
        }
    }

    /** Sends a guest to the login page with a message. */
    public static void redirectToLogin(HttpServletRequest request, HttpServletResponse response, String message)
            throws IOException {
        setFlash(request, "errorMessage", message);
        response.sendRedirect(request.getContextPath() + "/login");
    }

    /** Sends a user with the wrong role back to the dashboard with a message. */
    public static void denyAccess(HttpServletRequest request, HttpServletResponse response, String message)
            throws IOException {
        setFlash(request, "errorMessage", message);
        response.sendRedirect(request.getContextPath() + "/dashboard");
    }

    public static String trim(String value) {
        return value == null ? "" : value.trim();
    }

    /** Returns null if the value is empty or not a whole number. */
    public static Integer parseInt(String value) {
        try {
            return (value == null || value.trim().isEmpty()) ? null : Integer.valueOf(value.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /** Returns null if the value is empty or not a number. */
    public static Double parseDouble(String value) {
        try {
            return (value == null || value.trim().isEmpty()) ? null : Double.valueOf(value.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
