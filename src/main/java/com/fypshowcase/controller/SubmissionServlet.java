package com.fypshowcase.controller;

import java.io.IOException;
import java.sql.Date;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.fypshowcase.dao.FypProjectDAO;
import com.fypshowcase.dao.TechnologyDomainDAO;
import com.fypshowcase.model.FypProject;
import com.fypshowcase.model.TechnologyDomain;
import com.fypshowcase.model.User;
import com.fypshowcase.util.AuthUtil;

/**
 * GET  /submission[?projectId=..] - open a new form, or edit one of your own DRAFT projects.
 * POST /submission - action = save (DRAFT), submit (SUBMITTED) or delete.
 * Students only. A project can only be edited or deleted by its owner while it is a DRAFT.
 */
@WebServlet("/submission")
public class SubmissionServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private static final String URL_PATTERN = "^https?://\\S+$";

    private final FypProjectDAO projectDAO = new FypProjectDAO();
    private final TechnologyDomainDAO domainDAO = new TechnologyDomainDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User user = AuthUtil.getLoggedUser(request);
        if (!checkStudent(request, response, user)) {
            return;
        }
        AuthUtil.moveFlashToRequest(request);

        try {
            Integer projectId = AuthUtil.parseInt(request.getParameter("projectId"));
            if (projectId != null) {
                FypProject project = projectDAO.findById(projectId);
                String problem = checkEditable(project, user);
                if (problem != null) {
                    AuthUtil.setFlash(request, "errorMessage", problem);
                    response.sendRedirect(request.getContextPath() + "/dashboard");
                    return;
                }
                request.setAttribute("project", project);
            }
            request.setAttribute("domains", domainDAO.findAll());
        } catch (Exception e) {
            throw new ServletException("Could not open the submission form", e);
        }

        request.getRequestDispatcher("/submission.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User user = AuthUtil.getLoggedUser(request);
        if (!checkStudent(request, response, user)) {
            return;
        }

        String action = AuthUtil.trim(request.getParameter("action"));
        Integer idParam = AuthUtil.parseInt(request.getParameter("projectId"));
        int projectId = (idParam == null) ? 0 : idParam;

        try {
            // an existing project must belong to this student and still be a draft
            if (projectId != 0) {
                String problem = checkEditable(projectDAO.findById(projectId), user);
                if (problem != null) {
                    AuthUtil.setFlash(request, "errorMessage", problem);
                    response.sendRedirect(request.getContextPath() + "/dashboard");
                    return;
                }
            }

            if ("delete".equals(action)) {
                if (projectId == 0) {
                    AuthUtil.setFlash(request, "errorMessage", "There is no saved project to delete.");
                    response.sendRedirect(request.getContextPath() + "/submission");
                    return;
                }
                projectDAO.delete(projectId);
                AuthUtil.setFlash(request, "successMessage", "Project deleted.");
                response.sendRedirect(request.getContextPath() + "/dashboard");
                return;
            }

            if (!"save".equals(action) && !"submit".equals(action)) {
                AuthUtil.setFlash(request, "errorMessage", "Unknown action.");
                response.sendRedirect(request.getContextPath() + "/submission");
                return;
            }

            // read the form into a bean
            FypProject project = new FypProject();
            project.setProjectId(projectId);
            project.setStudentId(user.getUserId());
            project.setProjectTitle(AuthUtil.trim(request.getParameter("projectTitle")));
            Integer domainId = AuthUtil.parseInt(request.getParameter("domainId"));
            project.setDomainId(domainId == null ? 0 : domainId);
            Integer year = AuthUtil.parseInt(request.getParameter("projectYear"));
            project.setProjectYear(year == null ? 0 : year);
            project.setSupervisorName(AuthUtil.trim(request.getParameter("supervisorName")));
            project.setDescription(AuthUtil.trim(request.getParameter("description")));
            project.setDemoLink(AuthUtil.trim(request.getParameter("demoLink")));

            List<TechnologyDomain> domains = domainDAO.findAll();
            List<String> errors = validate(project, domains, year);

            if (errors.isEmpty() && projectDAO.titleExists(project.getProjectTitle(), projectId)) {
                errors.add("A project with this title already exists.");
            }

            if (!errors.isEmpty()) {
                request.setAttribute("errorMessage", String.join(" ", errors));
                request.setAttribute("project", project);
                request.setAttribute("domains", domains);
                request.getRequestDispatcher("/submission.jsp").forward(request, response);
                return;
            }

            if (project.getDemoLink().isEmpty()) {
                project.setDemoLink(null);
            }

            boolean submit = "submit".equals(action);
            project.setStatus(submit ? "SUBMITTED" : "DRAFT");
            project.setSubmissionDate(submit ? Date.valueOf(LocalDate.now()) : null);

            if (projectId == 0) {
                projectId = projectDAO.insert(project); // returns the new project id
            } else {
                projectDAO.update(project);
            }

            AuthUtil.setFlash(request, "successMessage",
                    submit ? "Project submitted for evaluation." : "Draft saved.");
            response.sendRedirect(request.getContextPath() + "/status?projectId=" + projectId);
        } catch (ServletException | IOException e) {
            throw e;
        } catch (Exception e) {
            throw new ServletException("Could not save the project", e);
        }
    }

    /** Only logged-in students may use this servlet. */
    private boolean checkStudent(HttpServletRequest request, HttpServletResponse response, User user)
            throws IOException {
        if (user == null) {
            AuthUtil.redirectToLogin(request, response, "Please log in as a student to submit a project.");
            return false;
        }
        if (!AuthUtil.isStudent(user)) {
            AuthUtil.denyAccess(request, response, "Only students can submit projects.");
            return false;
        }
        return true;
    }

    /** Returns an error message, or null if this user may edit the project. */
    private String checkEditable(FypProject project, User user) {
        if (project == null) {
            return "Project not found.";
        }
        if (project.getStudentId() != user.getUserId()) {
            return "You can only edit your own projects.";
        }
        if (!"DRAFT".equals(project.getStatus())) {
            return "Only draft projects can be edited or deleted.";
        }
        return null;
    }

    private List<String> validate(FypProject p, List<TechnologyDomain> domains, Integer year) {
        List<String> errors = new ArrayList<>();
        int maxYear = LocalDate.now().getYear() + 1;

        if (p.getProjectTitle().length() < 5 || p.getProjectTitle().length() > 200) {
            errors.add("Project title must be 5-200 characters.");
        }

        boolean domainFound = false;
        for (TechnologyDomain d : domains) {
            if (d.getDomainId() == p.getDomainId()) {
                domainFound = true;
                break;
            }
        }
        if (!domainFound) {
            errors.add("Please select a valid technology domain.");
        }

        if (year == null || year < 2000 || year > maxYear) {
            errors.add("Project year must be between 2000 and " + maxYear + ".");
        }
        if (p.getSupervisorName().length() < 3 || p.getSupervisorName().length() > 100) {
            errors.add("Supervisor name must be 3-100 characters.");
        }
        if (p.getDescription().length() < 20 || p.getDescription().length() > 2000) {
            errors.add("Description must be 20-2000 characters.");
        }
        if (!p.getDemoLink().isEmpty()
                && (p.getDemoLink().length() > 255 || !p.getDemoLink().matches(URL_PATTERN))) {
            errors.add("Demo link must be a valid http:// or https:// address.");
        }
        return errors;
    }
}
