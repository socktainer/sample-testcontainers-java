package com.example.testcontainers;

import org.junit.jupiter.api.Test;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.wait.strategy.LogMessageWaitStrategy;

import java.time.Duration;
import java.time.temporal.ChronoUnit;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test class that calls the service PostgreSQL methods
 */
class PostgreSQLServiceTest {

    @Test
    void testPostgreSQLSample() {
        GenericContainer<?> container = new GenericContainer<>("postgres:15")
                .withExposedPorts(5432)
                .withEnv("POSTGRES_DB", "test")
                .withEnv("POSTGRES_USER", "test")
                .withEnv("POSTGRES_PASSWORD", "test")
                .waitingFor(new LogMessageWaitStrategy()
                        .withRegEx(".*database system is ready to accept connections.*\\s")
                        .withTimes(2)
                        .withStartupTimeout(Duration.of(60, ChronoUnit.SECONDS)));

        try {
            container.start();
            
            // Assert container is running and port is mapped
            assertTrue(container.isRunning(), "Container should be running");
            assertNotNull(container.getMappedPort(5432), "Container should have mapped port 5432");
            assertTrue(container.getMappedPort(5432) > 0, "Mapped port should be greater than 0");

            String jdbcUrl = "jdbc:postgresql://" + container.getHost() + ":" + container.getMappedPort(5432) + "/test";

            // Create PostgreSQL service and test operations
            PostgreSQLService service = new PostgreSQLService(jdbcUrl, "test", "test");
            
            // Test create tables
            assertDoesNotThrow(() -> {
                service.createTables();
            }, "createTables should not throw exceptions");

            // Test create user
            assertDoesNotThrow(() -> {
                service.createUser("Test User", "test@example.com");
            }, "createUser should not throw exceptions");

            // Test get users and verify the user was created
            List<PostgreSQLService.User> users = assertDoesNotThrow(() -> {
                return service.getUsers();
            }, "getUsers should not throw exceptions");

            // Verify user was created successfully
            assertFalse(users.isEmpty(), "Users list should not be empty");
            boolean userFound = users.stream()
                    .anyMatch(user -> "Test User".equals(user.name()) && "test@example.com".equals(user.email()));
            assertTrue(userFound, "Created user should be found in the database");

        } finally {
            container.stop();
        }
    }

}
