package org.example.demoapp.jsf;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PersonJdbcRepository {

    private static final String DATABASE_NAME = "test";
    private static final String JDBC_DRIVER = "com.mysql.cj.jdbc.Driver";
    private static final String JDBC_URL =
            "jdbc:mysql://localhost:3306/" + DATABASE_NAME + "?createDatabaseIfNotExist=true&serverTimezone=UTC";
    private static final String JDBC_USER = "admin";
    private static final String JDBC_PASSWORD = "12345";

    public PersonJdbcRepository() {
        ensureDriver();
        ensureTable();
    }

    public List<PersonRow> findAll() {
        String sql = """
                SELECT id, first_name, last_name, email
                FROM person
                ORDER BY id
                """;
        List<PersonRow> rows = new ArrayList<>();

        try (Connection connection = openConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                rows.add(new PersonRow(
                        resultSet.getLong("id"),
                        resultSet.getString("first_name"),
                        resultSet.getString("last_name"),
                        resultSet.getString("email")
                ));
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to load persons from database", e);
        }

        return rows;
    }

    public void insert(String firstName, String lastName, String email) {
        String sql = """
                INSERT INTO person (first_name, last_name, email)
                VALUES (?, ?, ?)
                """;
        try (Connection connection = openConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, firstName);
            statement.setString(2, lastName);
            statement.setString(3, email);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to insert person", e);
        }
    }

    public void update(Long id, String firstName, String lastName, String email) {
        String sql = """
                UPDATE person
                SET first_name = ?, last_name = ?, email = ?
                WHERE id = ?
                """;
        try (Connection connection = openConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, firstName);
            statement.setString(2, lastName);
            statement.setString(3, email);
            statement.setLong(4, id);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to update person id=" + id, e);
        }
    }

    public void delete(Long id) {
        String sql = "DELETE FROM person WHERE id = ?";
        try (Connection connection = openConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to delete person id=" + id, e);
        }
    }

    private void ensureTable() {
        String sql = """
                CREATE TABLE IF NOT EXISTS person (
                    id BIGINT NOT NULL AUTO_INCREMENT,
                    first_name VARCHAR(100) NOT NULL,
                    last_name VARCHAR(100) NOT NULL,
                    email VARCHAR(255) NOT NULL,
                    PRIMARY KEY (id),
                    UNIQUE KEY uk_person_email (email)
                )
                """;
        try (Connection connection = openConnection();
             Statement statement = connection.createStatement()) {
            statement.execute(sql);
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to ensure table person exists", e);
        }
    }

    private Connection openConnection() throws SQLException {
        return DriverManager.getConnection(JDBC_URL, JDBC_USER, JDBC_PASSWORD);
    }

    private void ensureDriver() {
        try {
            Class.forName(JDBC_DRIVER);
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException("MySQL JDBC driver not found on runtime classpath", e);
        }
    }
}
