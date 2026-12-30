package com.fypshowcase.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.fypshowcase.model.TechnologyDomain;
import com.fypshowcase.util.DBConnection;

/** All SQL for the TECHNOLOGY_DOMAIN table. */
public class TechnologyDomainDAO {

    public List<TechnologyDomain> findAll() throws SQLException {
        String sql = "SELECT domain_id, domain_name FROM TECHNOLOGY_DOMAIN ORDER BY domain_name";
        List<TechnologyDomain> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                TechnologyDomain d = new TechnologyDomain();
                d.setDomainId(rs.getInt("domain_id"));
                d.setDomainName(rs.getString("domain_name"));
                list.add(d);
            }
        }
        return list;
    }
}
