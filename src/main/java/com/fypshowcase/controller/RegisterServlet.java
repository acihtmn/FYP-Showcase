package com.fypshowcase.controller;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.fypshowcase.dao.UserDAO;
import com.fypshowcase.model.User;
import com.fypshowcase.util.AuthUtil;
import com.fypshowcase.util.PasswordUtil;

@WebServlet("/register")
public class RegisterServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    // GROUP DECISION (checklist): may anyone register as Lecturer?
    // true  = lecturers can register, but only with a staff email ending in LECTURER_EMAIL_DOMAIN
    // false = the Lecturer option is rejected; lecturer accounts are added directly in the database
    private static final boolean ALLOW_LECTURER_REGISTRATION = true;
    private static final String LECTURER_EMAIL_DOMAIN = "@uitm.edu.my";

    private static final String NAME_PATTERN = "^[A-Za-z][A-Za-z @'./-]{2,99}$";
    private static final String EMAIL_PATTERN = "^[A-Za-z0-9._%+-]+@[A-Za-z0-9-]+(\\.[A-Za-z0-9-]+)+$";

    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.sendRedirect(request.getContextPath() + "/login");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String fullName = AuthUtil.trim(request.getParameter("fullName"));
        String email = AuthUtil.trim(request.getParameter("email")).toLowerCase();
        String password = request.getParameter("password");
        String confirmPassword = request.getParameter("confirmPassword");
        String role = AuthUtil.trim(request.getParameter("role"));

        if (password == null) {
            password = "";
        }

        List<String> errors = new ArrayList<>();

        // required fields and format
        if (!fullName.matches(NAME_PATTERN)) {
            errors.add("Full name must be 3-100 characters and contain letters only.");
        }
        if (email.length() > 100 || !email.matches(EMAIL_PATTERN)) {
            errors.add("Please enter a valid email address.");
        }
        if (password.length() < 8 || password.length() > 64
                || !password.matches(".*[A-Za-z].*") || !password.matches(".*[0-9].*")) {
            errors.add("Password must be 8-64 characters with at least one letter and one number.");
        }
        if (!password.equals(confirmPassword)) {
            errors.add("Passwords do not match.");
        }

        // role rules
        if (!AuthUtil.ROLE_STUDENT.equals(role) && !AuthUtil.ROLE_LECTURER.equals(role)) {
            errors.add("Please choose a valid role.");
        } else if (AuthUtil.ROLE_LECTURER.equals(role)) {
            if (!ALLOW_LECTURER_REGISTRATION) {
                errors.add("Lecturer accounts are created by the administrator.");
            } else if (!email.endsWith(LECTURER_EMAIL_DOMAIN)) {
                errors.add("Lecturers must register with a staff email ending in " + LECTURER_EMAIL_DOMAIN + ".");
            }
        }

        try {
            // duplicate account
            if (errors.isEmpty() && userDAO.emailExists(email)) {
                errors.add("An account with this email already exists.");
            }

            if (!errors.isEmpty()) {
                request.setAttribute("errorMessage", String.join(" ", errors));
                request.getRequestDispatcher("/login.jsp").forward(request, response);
                return;
            }

            User user = new User();
            user.setFullName(fullName);
            user.setEmail(email);
            user.setPassword(PasswordUtil.hash(password));
            user.setRole(role);
            userDAO.insert(user);
        } catch (ServletException | IOException e) {
            throw e;
        } catch (Exception e) {
            throw new ServletException("Registration failed: database error", e);
        }

        AuthUtil.setFlash(request, "successMessage", "Account created. Please log in.");
        response.sendRedirect(request.getContextPath() + "/login");
    }
}
