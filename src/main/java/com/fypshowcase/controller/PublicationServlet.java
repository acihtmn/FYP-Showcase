package com.fypshowcase.controller;

import java.io.IOException;
import java.sql.Date;
import java.time.LocalDate;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.fypshowcase.dao.FypProjectDAO;
import com.fypshowcase.model.FypProject;
import com.fypshowcase.model.User;
import com.fypshowcase.util.AuthUtil;

/**
 * POST /publication - lecturer sets a project to PUBLISHED or HIDDEN.
 * A project must be evaluated before it can be published or hidden.
 */
@WebServlet("/publication")
public class PublicationServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final FypProjectDAO projectDAO = new FypProjectDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.sendRedirect(request.getContextPath() + "/showcase");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User user = AuthUtil.getLoggedUser(request);
        if (user == null) {
            AuthUtil.redirectToLogin(request, response, "Please log in as a lecturer.");
            return;
        }
        if (!AuthUtil.isLecturer(user)) {
            AuthUtil.denyAccess(request, response, "Only lecturers can change publication status.");
            return;
        }

        Integer projectId = AuthUtil.parseInt(request.getParameter("projectId"));
        String newStatus = AuthUtil.trim(request.getParameter("status"));

        try {
            FypProject project = (projectId == null) ? null : projectDAO.findById(projectId);
            if (project == null) {
                AuthUtil.setFlash(request, "errorMessage", "Project not found.");
                response.sendRedirect(request.getContextPath() + "/showcase");
                return;
            }

            String backToProject = request.getContextPath() + "/status?projectId=" + projectId;
            String current = project.getStatus();

            if (!"PUBLISHED".equals(newStatus) && !"HIDDEN".equals(newStatus)) {
                AuthUtil.setFlash(request, "errorMessage", "Publication status must be Published or Hidden.");
            } else if ("DRAFT".equals(current) || "SUBMITTED".equals(current)) {
                AuthUtil.setFlash(request, "errorMessage", "Evaluate the project before publishing or hiding it.");
            } else if (newStatus.equals(current)) {
                AuthUtil.setFlash(request, "successMessage", "Status is already " + current + ".");
            } else {
                if ("PUBLISHED".equals(newStatus)) {
                    projectDAO.publish(projectId, Date.valueOf(LocalDate.now()));
                    AuthUtil.setFlash(request, "successMessage", "Project published. Guests can now see it.");
                } else {
                    projectDAO.updateStatus(projectId, "HIDDEN");
                    AuthUtil.setFlash(request, "successMessage", "Project hidden from the public showcase.");
                }
            }
            response.sendRedirect(backToProject);
        } catch (Exception e) {
            throw new ServletException("Could not update publication status", e);
        }
    }
}
