package com.example.testcontainers;

import java.util.List;

/**
 * Sample application demonstrating PostgreSQL database operations
 */
public class PostgreSQLSample {

    public static void main(String[] args) {
        // Get connection details from system properties (required)
        String jdbcUrl = System.getProperty("jdbc.url");
        String username = System.getProperty("db.username");
        String password = System.getProperty("db.password");

        if (jdbcUrl == null || jdbcUrl.isEmpty()) {
            System.err.println("ERROR: jdbc.url system property is required");
            System.exit(1);
        }
        if (username == null || username.isEmpty()) {
            System.err.println("ERROR: db.username system property is required");
            System.exit(1);
        }
        if (password == null || password.isEmpty()) {
            System.err.println("ERROR: db.password system property is required");
            System.exit(1);
        }

        try {
            System.out.println("Connecting to: " + jdbcUrl);

            // Create PostgreSQL service
            PostgreSQLService service = new PostgreSQLService(jdbcUrl, username, password);

            // Perform database operations
            service.createTables();
            service.createUser("John Doe", "john.doe@example.com");
            service.createUser("Jane Smith", "jane.smith@example.com");
            
            List<PostgreSQLService.User> users = service.getUsers();
            System.out.println("\nUsers retrieved:");
            for (PostgreSQLService.User user : users) {
                System.out.printf("ID: %d, Name: %s, Email: %s%n", user.id(), user.name(), user.email());
            }

        } catch (Exception e) {
            System.err.println("Error performing database operations: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
