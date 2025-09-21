package com.example.testcontainers;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * PostgreSQL service for database operations
 */
public class PostgreSQLService {
    
    private final String jdbcUrl;
    private final String username;
    private final String password;

    public PostgreSQLService(String jdbcUrl, String username, String password) {
        this.jdbcUrl = jdbcUrl;
        this.username = username;
        this.password = password;
    }

    /**
     * Create the users table
     */
    public void createTables() throws SQLException {
        try (Connection connection = DriverManager.getConnection(jdbcUrl, username, password)) {
            System.out.println("Connected to PostgreSQL database!");

            String createTableSQL = """
                    CREATE TABLE IF NOT EXISTS users (
                        id SERIAL PRIMARY KEY,
                        name VARCHAR(100) NOT NULL,
                        email VARCHAR(100) UNIQUE NOT NULL
                    )
                    """;

            try (PreparedStatement stmt = connection.prepareStatement(createTableSQL)) {
                stmt.execute();
                System.out.println("Table 'users' created successfully!");
            }
        }
    }

    /**
     * Create a new user
     */
    public void createUser(String name, String email) throws SQLException {
        try (Connection connection = DriverManager.getConnection(jdbcUrl, username, password)) {
            String insertSQL = "INSERT INTO users (name, email) VALUES (?, ?)";
            try (PreparedStatement stmt = connection.prepareStatement(insertSQL)) {
                stmt.setString(1, name);
                stmt.setString(2, email);
                stmt.executeUpdate();
                System.out.printf("User '%s' created successfully!%n", name);
            }
        }
    }

    /**
     * Get all users from the database
     */
    public List<User> getUsers() throws SQLException {
        List<User> users = new ArrayList<>();
        
        try (Connection connection = DriverManager.getConnection(jdbcUrl, username, password)) {
            String selectSQL = "SELECT id, name, email FROM users";
            try (PreparedStatement stmt = connection.prepareStatement(selectSQL);
                 ResultSet rs = stmt.executeQuery()) {

                while (rs.next()) {
                    int id = rs.getInt("id");
                    String name = rs.getString("name");
                    String email = rs.getString("email");
                    users.add(new User(id, name, email));
                }
            }
        }
        
        return users;
    }

    /**
     * User record
     */
    public record User(int id, String name, String email) {}
}
