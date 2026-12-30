package com.fypshowcase.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.fypshowcase.model.EvaluationWeight;
import com.fypshowcase.util.DBConnection;

/** All SQL for the EVALUATION_WEIGHT table. */
public class EvaluationWeightDAO {

    /** Returns all criteria weights. An empty list makes the servlet use the default 40/30/30. */
    public List<EvaluationWeight> findAll() throws SQLException {
        String sql = "SELECT criterion, weight_percentage FROM EVALUATION_WEIGHT "
                   + "ORDER BY weight_percentage DESC, criterion";
        List<EvaluationWeight> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                EvaluationWeight w = new EvaluationWeight();
                w.setCriterion(rs.getString("criterion"));
                w.setWeightPercentage(rs.getInt("weight_percentage"));
                list.add(w);
            }
        }
        return list;
    }
}
