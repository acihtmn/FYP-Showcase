package com.fypshowcase.controller;

import java.io.IOException;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import com.fypshowcase.dao.UserDAO;
import com.fypshowcase.model.User;
import com.fypshowcase.util.AuthUtil;
import com.fypshowcase.util.PasswordUtil;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final int SESSION_TIMEOUT_SECONDS = 30 * 60;

    private final UserDAO userDAO = new UserDAO();

    /** Shows the login page (and any message from a redirect). */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (AuthUtil.getLoggedUser(request) != null) {
            response.sendRedirect(request.getContextPath() + "/dashboard");
            return;
        }
        AuthUtil.moveFlashToRequest(request);
        request.getRequestDispatcher("/login.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String email = AuthUtil.trim(request.getParameter("email")).toLowerCase();
        String password = request.getParameter("password");

        if (email.isEmpty() || password == null || password.isEmpty()) {
            showError(request, response, "Please enter your email and password.");
            return;
        }

        User user;
        try {
            user = userDAO.findByEmail(email);
        } catch (Exception e) {
            throw new ServletException("Login failed: database error", e);
        }

        // same message for wrong email and wrong password, so attackers cannot tell which one is wrong
        if (user == null || !PasswordUtil.verify(password, user.getPassword())) {
            showError(request, response, "Invalid email or password.");
            return;
        }

        // start a fresh session after login (prevents session fixation)
        HttpSession oldSession = request.getSession(false);
        if (oldSession != null) {
            oldSession.invalidate();
        }
        HttpSession session = request.getSession(true);
        session.setMaxInactiveInterval(SESSION_TIMEOUT_SECONDS);

        user.setPassword(null); // never keep the hash in the session
        session.setAttribute("loggedUser", user);

        response.sendRedirect(request.getContextPath() + "/dashboard");
    }

    private void showError(HttpServletRequest request, HttpServletResponse response, String message)
            throws ServletException, IOException {
        request.setAttribute("errorMessage", message);
        request.getRequestDispatcher("/login.jsp").forward(request, response);
    }
}
