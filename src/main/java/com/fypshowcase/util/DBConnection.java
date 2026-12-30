package com.fypshowcase.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/** Opens a JDBC connection to the fyp_showcase database. */
public final class DBConnection {

    // XAMPP default: user root, no password. Change PASSWORD if your MySQL has one.
    private static final String URL = "jdbc:mysql://localhost:3306/fyp_showcase";
    private static final String USER = "root";
    private static final String PASSWORD = "";

    private DBConnection() {
    }

    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("MySQL JDBC driver not found. Put mysql-connector-j in WEB-INF/lib.", e);
        }
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
