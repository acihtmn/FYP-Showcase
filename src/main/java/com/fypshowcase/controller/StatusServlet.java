package com.fypshowcase.controller;

import java.io.IOException;
import java.util.HashSet;
import java.util.Set;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import com.fypshowcase.dao.EvaluationDAO;
import com.fypshowcase.dao.FypProjectDAO;
import com.fypshowcase.dao.ProjectViewDAO;
import com.fypshowcase.model.FypProject;
import com.fypshowcase.model.User;
import com.fypshowcase.util.AuthUtil;

/**
 * GET /status?projectId=... - project detail and status.
 * Access rules:
 *  - PUBLISHED projects: anyone (guests too)
 *  - the owner (student) can always see their own project
 *  - lecturers can see any project except drafts
 *  - evaluation data only goes to the owner and lecturers, never to guests
 * A view is recorded once per session for published projects (not by the owner).
 */
@WebServlet("/status")
public class StatusServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final FypProjectDAO projectDAO = new FypProjectDAO();
    private final EvaluationDAO evaluationDAO = new EvaluationDAO();
    private final ProjectViewDAO viewDAO = new ProjectViewDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        AuthUtil.moveFlashToRequest(request);
        User user = AuthUtil.getLoggedUser(request);
        Integer projectId = AuthUtil.parseInt(request.getParameter("projectId"));

        try {
            FypProject project = (projectId == null) ? null : projectDAO.findById(projectId);

            if (project != null) {
                boolean isOwner = user != null && user.getUserId() == project.getStudentId();
                boolean isLecturer = AuthUtil.isLecturer(user);
                boolean isPublished = "PUBLISHED".equals(project.getStatus());
                boolean isDraft = "DRAFT".equals(project.getStatus());

                boolean canView = isPublished || isOwner || (isLecturer && !isDraft);

                if (!canView) {
                    project = null; // show "Project not found" instead of revealing it exists
                } else {
                    if (isOwner || isLecturer) {
                        request.setAttribute("evaluation", evaluationDAO.findByProjectId(project.getProjectId()));
                    }
                    if (isPublished && !isOwner) {
                        recordView(request, user, project.getProjectId());
                    }
                }
            }

            request.setAttribute("project", project);
        } catch (Exception e) {
            throw new ServletException("Could not load project", e);
        }

        request.getRequestDispatcher("/status.jsp").forward(request, response);
    }

    /** Records one view per project per session, so refreshing the page does not inflate the count. */
    @SuppressWarnings("unchecked")
    private void recordView(HttpServletRequest request, User user, int projectId) {
        HttpSession session = request.getSession();
        Set<Integer> viewed = (Set<Integer>) session.getAttribute("viewedProjects");
        if (viewed == null) {
            viewed = new HashSet<>();
            session.setAttribute("viewedProjects", viewed);
        }
        if (!viewed.add(projectId)) {
            return; // already counted in this session
        }

        String viewerType = (user == null) ? "GUEST" : user.getRole(); // GUEST, STUDENT or LECTURER
        try {
            viewDAO.insert(projectId, viewerType);
        } catch (Exception e) {
            // a failed view log should not stop the page from loading
            log("Could not record project view for project " + projectId, e);
        }
    }
}
