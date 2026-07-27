package db;

import java.sql.*;

public class DB {
    private Connection connection;
    private static final String URL = "jdbc:mariadb://localhost:3306/Projekt2026";
    private static final String USER = "root";
    private static final String PASSWORD = "";

    public DB() throws SQLException {
        connection = DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public void connect() throws SQLException {
        connection = DriverManager.getConnection(URL, USER, PASSWORD);
        System.out.println("✓ MariaDB verbunden!");
    }

    public void executeUpdate(String sql) throws SQLException {
        connection.createStatement().executeUpdate(sql);
    }

    public ResultSet executeQuery(String sql) throws SQLException {
        return connection.createStatement().executeQuery(sql);
    }

    public void close() throws SQLException {
        if (connection != null) connection.close();
    }
}