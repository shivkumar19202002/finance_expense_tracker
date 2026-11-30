
package com.finance.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    private static final String URL =
            "jdbc:mysql://localhost:3306/finance_tracker";

    private static final String USER = "root";

    // Keep your actual MySQL password here
    private static final String PASSWORD = "Admin123";

    public static Connection getConnection()
            throws SQLException {

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException(
                    "MySQL JDBC driver was not found.", e);
        }

        return DriverManager.getConnection(
                URL, USER, PASSWORD);
    }
}
