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

import com.fypshowcase.dao.EvaluationDAO;
import com.fypshowcase.dao.EvaluationWeightDAO;
import com.fypshowcase.dao.FypProjectDAO;
import com.fypshowcase.model.Evaluation;
import com.fypshowcase.model.EvaluationWeight;
import com.fypshowcase.model.FypProject;
import com.fypshowcase.model.User;
import com.fypshowcase.service.ScoringService;
import com.fypshowcase.util.AuthUtil;

/**
 * GET  /evaluate?projectId=.. - open the evaluation form.
 * POST /evaluate - validate scores and weights, calculate the weighted final score, save it.
 * Lecturers only. Only SUBMITTED or EVALUATED projects can be evaluated.
 * One evaluation per project; only the lecturer who made it can change it.
 */
@WebServlet("/evaluate")
public class EvaluationServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final FypProjectDAO projectDAO = new FypProjectDAO();
    private final EvaluationDAO evaluationDAO = new EvaluationDAO();
    private final EvaluationWeightDAO weightDAO = new EvaluationWeightDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User user = AuthUtil.getLoggedUser(request);
        if (!checkLecturer(request, response, user)) {
            return;
        }
        AuthUtil.moveFlashToRequest(request);

        try {
            Integer projectId = AuthUtil.parseInt(request.getParameter("projectId"));
            FypProject project = (projectId == null) ? null : projectDAO.findById(projectId);

            String problem = checkEvaluable(project);
            if (problem != null) {
                AuthUtil.setFlash(request, "errorMessage", problem);
                response.sendRedirect(request.getContextPath()
                        + (project == null ? "/showcase" : "/status?projectId=" + project.getProjectId()));
                return;
            }

            request.setAttribute("project", project);
            request.setAttribute("weights", loadWeights());
            request.setAttribute("evaluation", evaluationDAO.findByProjectId(project.getProjectId()));
        } catch (ServletException | IOException e) {
            throw e;
        } catch (Exception e) {
            throw new ServletException("Could not open the evaluation form", e);
        }

        request.getRequestDispatcher("/evaluation.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User user = AuthUtil.getLoggedUser(request);
        if (!checkLecturer(request, response, user)) {
            return;
        }

        try {
            Integer projectId = AuthUtil.parseInt(request.getParameter("projectId"));
            FypProject project = (projectId == null) ? null : projectDAO.findById(projectId);

            String problem = checkEvaluable(project);
            if (problem != null) {
                AuthUtil.setFlash(request, "errorMessage", problem);
                response.sendRedirect(request.getContextPath() + "/showcase");
                return;
            }

            Double prototype = AuthUtil.parseDouble(request.getParameter("prototypeScore"));
            Double report = AuthUtil.parseDouble(request.getParameter("reportScore"));
            Double presentation = AuthUtil.parseDouble(request.getParameter("presentationScore"));

            List<EvaluationWeight> weights = loadWeights();
            ScoringService scoring = new ScoringService(weights);
            Evaluation existing = evaluationDAO.findByProjectId(projectId);

            // keep what the lecturer typed, so the form can be shown again on error
            Evaluation evaluation = (existing != null) ? existing : new Evaluation();
            evaluation.setProjectId(projectId);
            evaluation.setLecturerId(user.getUserId());

            List<String> errors = new ArrayList<>();
            if (prototype == null || report == null || presentation == null) {
                errors.add("All three scores are required and must be numbers.");
            } else {
                evaluation.setPrototypeScore(prototype);
                evaluation.setReportScore(report);
                evaluation.setPresentationScore(presentation);
                errors.addAll(scoring.validate(prototype, report, presentation));
            }
            if (existing != null && existing.getLecturerId() != user.getUserId()) {
                errors.add("This project has already been evaluated by another lecturer.");
            }

            if (!errors.isEmpty()) {
                request.setAttribute("errorMessage", String.join(" ", errors));
                request.setAttribute("project", project);
                request.setAttribute("weights", weights);
                request.setAttribute("evaluation", evaluation);
                request.getRequestDispatcher("/evaluation.jsp").forward(request, response);
                return;
            }

            // business logic: weighted final score
            double finalScore = scoring.calculateFinalScore(prototype, report, presentation);
            evaluation.setFinalScore(finalScore);
            evaluation.setEvaluationDate(Date.valueOf(LocalDate.now()));

            if (existing == null) {
                evaluationDAO.insert(evaluation);
            } else {
                evaluationDAO.update(evaluation);
            }

            if ("SUBMITTED".equals(project.getStatus())) {
                projectDAO.updateStatus(projectId, "EVALUATED");
            }

            AuthUtil.setFlash(request, "successMessage",
                    "Evaluation saved. Final score: " + String.format("%.2f", finalScore));
            response.sendRedirect(request.getContextPath() + "/status?projectId=" + projectId);
        } catch (ServletException | IOException e) {
            throw e;
        } catch (Exception e) {
            throw new ServletException("Could not save the evaluation", e);
        }
    }

    /** Weights from EVALUATION_WEIGHT, or the default 40/30/30 if the table is empty. */
    private List<EvaluationWeight> loadWeights() throws Exception {
        List<EvaluationWeight> weights = weightDAO.findAll();
        return (weights == null || weights.isEmpty()) ? ScoringService.defaultWeights() : weights;
    }

    private boolean checkLecturer(HttpServletRequest request, HttpServletResponse response, User user)
            throws IOException {
        if (user == null) {
            AuthUtil.redirectToLogin(request, response, "Please log in as a lecturer to evaluate projects.");
            return false;
        }
        if (!AuthUtil.isLecturer(user)) {
            AuthUtil.denyAccess(request, response, "Only lecturers can evaluate projects.");
            return false;
        }
        return true;
    }

    /** Returns an error message, or null if the project can be evaluated now. */
    private String checkEvaluable(FypProject project) {
        if (project == null) {
            return "Project not found.";
        }
        String status = project.getStatus();
        if ("DRAFT".equals(status)) {
            return "This project has not been submitted yet.";
        }
        if ("PUBLISHED".equals(status) || "HIDDEN".equals(status)) {
            return "This project has already been through publication and can no longer be evaluated.";
        }
        return null; // SUBMITTED or EVALUATED
    }
}
