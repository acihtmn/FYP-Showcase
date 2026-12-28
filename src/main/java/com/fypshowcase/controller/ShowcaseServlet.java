package com.fypshowcase.controller;

import java.io.IOException;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.fypshowcase.dao.FypProjectDAO;
import com.fypshowcase.dao.TechnologyDomainDAO;
import com.fypshowcase.model.User;
import com.fypshowcase.util.AuthUtil;

/**
 * GET /showcase - list and search projects.
 * Guests and students see PUBLISHED projects only.
 * Lecturers see every non-draft project and can filter by status.
 */
@WebServlet("/showcase")
public class ShowcaseServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private static final List<String> LECTURER_STATUSES =
            Arrays.asList("SUBMITTED", "EVALUATED", "PUBLISHED", "HIDDEN");

    private final FypProjectDAO projectDAO = new FypProjectDAO();
    private final TechnologyDomainDAO domainDAO = new TechnologyDomainDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        AuthUtil.moveFlashToRequest(request);
        User user = AuthUtil.getLoggedUser(request);

        String keyword = AuthUtil.trim(request.getParameter("keyword"));
        Integer domainId = AuthUtil.parseInt(request.getParameter("domainId"));
        Integer year = AuthUtil.parseInt(request.getParameter("year"));
        String status = AuthUtil.trim(request.getParameter("status"));

        if (keyword.length() > 100) {
            keyword = keyword.substring(0, 100);
        }

        // which statuses this user may see
        List<String> statuses;
        if (AuthUtil.isLecturer(user)) {
            statuses = LECTURER_STATUSES.contains(status) ? Collections.singletonList(status) : LECTURER_STATUSES;
        } else {
            statuses = Collections.singletonList("PUBLISHED");
        }

        try {
            request.setAttribute("projects",
                    projectDAO.search(keyword.isEmpty() ? null : keyword, domainId, year, statuses));
            request.setAttribute("domains", domainDAO.findAll());
        } catch (Exception e) {
            throw new ServletException("Could not load projects", e);
        }

        request.getRequestDispatcher("/showcase.jsp").forward(request, response);
    }
}
