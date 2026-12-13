
package com.ah.week14.lotto;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {

    // MySQL database connection details
    private static final String URL =
            "jdbc:mysql://localhost:3306/lotto_db";

    private static final String USER = "root";

    // Replace with your actual MySQL root password
    private static final String PASSWORD = "A64@_planet";

    // Establish database connection
    public static Connection getConnection() throws SQLException {

        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
