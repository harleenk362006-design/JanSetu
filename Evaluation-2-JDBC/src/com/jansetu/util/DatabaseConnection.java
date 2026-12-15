
package com.jansetu.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseConnection {
    private static final String URL = setting("JANSETU_DB_URL",
            "jdbc:mysql://localhost:3306/jansetu_db?createDatabaseIfNotExist=true");
    private static final String USER = setting("JANSETU_DB_USER", "root");
    private static final String PASSWORD = setting("JANSETU_DB_PASSWORD", "");

    private static String setting(String name, String defaultValue) {
        String value = System.getenv(name);
        return value == null ? defaultValue : value;
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public static void createTables() throws SQLException {
        String[] tables = {
            "CREATE TABLE IF NOT EXISTS users ("
                + "id VARCHAR(20) PRIMARY KEY, role VARCHAR(10) NOT NULL, name VARCHAR(100) NOT NULL, "
                + "email VARCHAR(100) NOT NULL UNIQUE, phone VARCHAR(10) NOT NULL, "
                + "password_hash VARCHAR(100) NOT NULL, department_id VARCHAR(10))",
            "CREATE TABLE IF NOT EXISTS complaints ("
                + "id VARCHAR(20) PRIMARY KEY, citizen_id VARCHAR(20) NOT NULL, officer_id VARCHAR(20), "
                + "department_id VARCHAR(10), title VARCHAR(150) NOT NULL, description VARCHAR(500) NOT NULL, "
                + "category VARCHAR(20) NOT NULL, status VARCHAR(20) NOT NULL, priority VARCHAR(10) NOT NULL, "
                + "house VARCHAR(100), area VARCHAR(100), city VARCHAR(100), state_name VARCHAR(100), "
                + "pincode VARCHAR(10), created_at DATETIME(6) NOT NULL, deadline DATETIME(6) NOT NULL, "
                + "FOREIGN KEY (citizen_id) REFERENCES users(id), "
                + "FOREIGN KEY (officer_id) REFERENCES users(id))",
            "CREATE TABLE IF NOT EXISTS complaint_history ("
                + "complaint_id VARCHAR(20) NOT NULL, seq INT NOT NULL, changed_at DATETIME(6) NOT NULL, "
                + "status VARCHAR(20) NOT NULL, note VARCHAR(200), PRIMARY KEY (complaint_id, seq), "
                + "FOREIGN KEY (complaint_id) REFERENCES complaints(id) ON DELETE CASCADE)",
            "CREATE TABLE IF NOT EXISTS feedback ("
                + "complaint_id VARCHAR(20) PRIMARY KEY, citizen_id VARCHAR(20) NOT NULL, "
                + "rating INT NOT NULL, remarks VARCHAR(500), "
                + "FOREIGN KEY (complaint_id) REFERENCES complaints(id) ON DELETE CASCADE)",
            "CREATE TABLE IF NOT EXISTS work_orders ("
                + "id VARCHAR(20) PRIMARY KEY, complaint_id VARCHAR(20) NOT NULL, "
                + "officer_id VARCHAR(20) NOT NULL, task VARCHAR(200), created_at DATETIME(6) NOT NULL, "
                + "FOREIGN KEY (complaint_id) REFERENCES complaints(id) ON DELETE CASCADE)"
        };
        try (Connection con = getConnection();
             Statement statement = con.createStatement()) {
            for (String sql : tables) {
                statement.executeUpdate(sql);
            }
        }
    }
}
