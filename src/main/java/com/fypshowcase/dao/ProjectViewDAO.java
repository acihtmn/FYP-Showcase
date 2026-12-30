package com.fypshowcase.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

import com.fypshowcase.util.DBConnection;

/** All SQL for the PROJECT_VIEW table. */
public class ProjectViewDAO {

    /** Logs one view. viewerType is GUEST, STUDENT or LECTURER; the time is set by MySQL. */
    public boolean insert(int projectId, String viewerType) throws SQLException {
        String sql = "INSERT INTO PROJECT_VIEW (project_id, viewer_type, view_datetime) VALUES (?, ?, NOW())";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, projectId);
            ps.setString(2, viewerType);
            return ps.executeUpdate() > 0;
        }
    }
}
