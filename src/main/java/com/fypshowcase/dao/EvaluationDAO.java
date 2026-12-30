package com.fypshowcase.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import com.fypshowcase.model.Evaluation;
import com.fypshowcase.util.DBConnection;

/** All SQL for the EVALUATION table. */
public class EvaluationDAO {

    /** Returns the evaluation for a project, or null if it has not been evaluated yet. */
    public Evaluation findByProjectId(int projectId) throws SQLException {
        String sql = "SELECT evaluation_id, project_id, lecturer_id, prototype_score, report_score, "
                   + "presentation_score, final_score, evaluation_date FROM EVALUATION WHERE project_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, projectId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                Evaluation e = new Evaluation();
                e.setEvaluationId(rs.getInt("evaluation_id"));
                e.setProjectId(rs.getInt("project_id"));
                e.setLecturerId(rs.getInt("lecturer_id"));
                e.setPrototypeScore(rs.getDouble("prototype_score"));
                e.setReportScore(rs.getDouble("report_score"));
                e.setPresentationScore(rs.getDouble("presentation_score"));
                e.setFinalScore(rs.getDouble("final_score"));
                e.setEvaluationDate(rs.getDate("evaluation_date"));
                return e;
            }
        }
    }

    public boolean insert(Evaluation e) throws SQLException {
        String sql = "INSERT INTO EVALUATION (project_id, lecturer_id, prototype_score, report_score, "
                   + "presentation_score, final_score, evaluation_date) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, e.getProjectId());
            ps.setInt(2, e.getLecturerId());
            ps.setDouble(3, e.getPrototypeScore());
            ps.setDouble(4, e.getReportScore());
            ps.setDouble(5, e.getPresentationScore());
            ps.setDouble(6, e.getFinalScore());
            ps.setDate(7, e.getEvaluationDate());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean update(Evaluation e) throws SQLException {
        String sql = "UPDATE EVALUATION SET lecturer_id = ?, prototype_score = ?, report_score = ?, "
                   + "presentation_score = ?, final_score = ?, evaluation_date = ? WHERE project_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, e.getLecturerId());
            ps.setDouble(2, e.getPrototypeScore());
            ps.setDouble(3, e.getReportScore());
            ps.setDouble(4, e.getPresentationScore());
            ps.setDouble(5, e.getFinalScore());
            ps.setDate(6, e.getEvaluationDate());
            ps.setInt(7, e.getProjectId());
            return ps.executeUpdate() > 0;
        }
    }
}
