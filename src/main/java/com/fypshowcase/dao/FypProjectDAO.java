package com.fypshowcase.dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import com.fypshowcase.model.FypProject;
import com.fypshowcase.util.DBConnection;

/** All SQL for the FYP_PROJECT table. */
public class FypProjectDAO {

    // studentName comes from USERS, viewCount is counted from PROJECT_VIEW
    private static final String SELECT_BASE =
            "SELECT p.project_id, p.student_id, p.domain_id, p.project_title, p.project_year, "
          + "p.supervisor_name, p.description, p.demo_link, p.status, p.submission_date, p.published_date, "
          + "u.full_name AS student_name, "
          + "(SELECT COUNT(*) FROM PROJECT_VIEW v WHERE v.project_id = p.project_id) AS view_count "
          + "FROM FYP_PROJECT p JOIN USERS u ON u.user_id = p.student_id ";

    /** Returns one project, or null if not found. */
    public FypProject findById(int projectId) throws SQLException {
        String sql = SELECT_BASE + "WHERE p.project_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, projectId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    /**
     * Search with optional filters. A null keyword, domainId or year means "any".
     * Only projects whose status is in the statuses list are returned.
     */
    public List<FypProject> search(String keyword, Integer domainId, Integer year, List<String> statuses)
            throws SQLException {
        List<FypProject> list = new ArrayList<>();
        if (statuses == null || statuses.isEmpty()) {
            return list;
        }

        StringBuilder sql = new StringBuilder(SELECT_BASE).append("WHERE p.status IN (");
        for (int i = 0; i < statuses.size(); i++) {
            sql.append(i == 0 ? "?" : ", ?");
        }
        sql.append(")");
        if (keyword != null) {
            sql.append(" AND p.project_title LIKE ?");
        }
        if (domainId != null) {
            sql.append(" AND p.domain_id = ?");
        }
        if (year != null) {
            sql.append(" AND p.project_year = ?");
        }
        sql.append(" ORDER BY p.project_id DESC");

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql.toString())) {
            int i = 1;
            for (String status : statuses) {
                ps.setString(i++, status);
            }
            if (keyword != null) {
                ps.setString(i++, "%" + keyword + "%");
            }
            if (domainId != null) {
                ps.setInt(i++, domainId);
            }
            if (year != null) {
                ps.setInt(i++, year);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    /** Inserts a project and returns its new project_id. */
    public int insert(FypProject p) throws SQLException {
        String sql = "INSERT INTO FYP_PROJECT (student_id, domain_id, project_title, project_year, "
                   + "supervisor_name, description, demo_link, status, submission_date) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, p.getStudentId());
            ps.setInt(2, p.getDomainId());
            ps.setString(3, p.getProjectTitle());
            ps.setInt(4, p.getProjectYear());
            ps.setString(5, p.getSupervisorName());
            ps.setString(6, p.getDescription());
            ps.setString(7, p.getDemoLink());
            ps.setString(8, p.getStatus());
            ps.setDate(9, p.getSubmissionDate());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                return keys.next() ? keys.getInt(1) : 0;
            }
        }
    }

    public boolean update(FypProject p) throws SQLException {
        String sql = "UPDATE FYP_PROJECT SET domain_id = ?, project_title = ?, project_year = ?, "
                   + "supervisor_name = ?, description = ?, demo_link = ?, status = ?, submission_date = ? "
                   + "WHERE project_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, p.getDomainId());
            ps.setString(2, p.getProjectTitle());
            ps.setInt(3, p.getProjectYear());
            ps.setString(4, p.getSupervisorName());
            ps.setString(5, p.getDescription());
            ps.setString(6, p.getDemoLink());
            ps.setString(7, p.getStatus());
            ps.setDate(8, p.getSubmissionDate());
            ps.setInt(9, p.getProjectId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int projectId) throws SQLException {
        String sql = "DELETE FROM FYP_PROJECT WHERE project_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, projectId);
            return ps.executeUpdate() > 0;
        }
    }

    /** True if another project already uses this title (case-insensitive). excludeProjectId 0 = none. */
    public boolean titleExists(String title, int excludeProjectId) throws SQLException {
        String sql = "SELECT 1 FROM FYP_PROJECT WHERE LOWER(project_title) = LOWER(?) AND project_id <> ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, title);
            ps.setInt(2, excludeProjectId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public boolean updateStatus(int projectId, String status) throws SQLException {
        String sql = "UPDATE FYP_PROJECT SET status = ? WHERE project_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, projectId);
            return ps.executeUpdate() > 0;
        }
    }

    /** Sets status to PUBLISHED and records the publish date. */
    public boolean publish(int projectId, Date publishedDate) throws SQLException {
        String sql = "UPDATE FYP_PROJECT SET status = 'PUBLISHED', published_date = ? WHERE project_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setDate(1, publishedDate);
            ps.setInt(2, projectId);
            return ps.executeUpdate() > 0;
        }
    }

    private FypProject mapRow(ResultSet rs) throws SQLException {
        FypProject p = new FypProject();
        p.setProjectId(rs.getInt("project_id"));
        p.setStudentId(rs.getInt("student_id"));
        p.setDomainId(rs.getInt("domain_id"));
        p.setProjectTitle(rs.getString("project_title"));
        p.setProjectYear(rs.getInt("project_year"));
        p.setSupervisorName(rs.getString("supervisor_name"));
        p.setDescription(rs.getString("description"));
        p.setDemoLink(rs.getString("demo_link"));
        p.setStatus(rs.getString("status"));
        p.setSubmissionDate(rs.getDate("submission_date"));
        p.setPublishedDate(rs.getDate("published_date"));
        p.setStudentName(rs.getString("student_name"));
        p.setViewCount(rs.getInt("view_count"));
        return p;
    }
}
