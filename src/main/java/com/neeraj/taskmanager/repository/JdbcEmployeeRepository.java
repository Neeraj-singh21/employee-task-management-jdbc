// Author: Neeraj Singh

package com.neeraj.taskmanager.repository;

import com.neeraj.taskmanager.config.DatabaseConnection;
import com.neeraj.taskmanager.config.DatabaseErrorTranslator;
import com.neeraj.taskmanager.exception.DatabaseException;
import com.neeraj.taskmanager.exception.NotFoundException;
import com.neeraj.taskmanager.model.Employee;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Plain JDBC implementation of EmployeeRepository.
 * Uses PreparedStatement everywhere, reads generated keys on insert, pushes
 * search down to SQL, and wraps task reassignment + delete in an explicit transaction.
 */
public class JdbcEmployeeRepository implements EmployeeRepository {

    private static final String INSERT_SQL =
            "INSERT INTO employees (name, email, department, role) VALUES (?, ?, ?, ?)";

    private static final String SELECT_BY_ID_SQL =
            "SELECT id, name, email, department, role, created_at FROM employees WHERE id = ?";

    private static final String SELECT_BY_EMAIL_SQL =
            "SELECT id, name, email, department, role, created_at FROM employees WHERE LOWER(email) = LOWER(?)";

    private static final String SELECT_ALL_SQL =
            "SELECT id, name, email, department, role, created_at FROM employees ORDER BY id ASC";

    private static final String SEARCH_SQL =
            "SELECT id, name, email, department, role, created_at " +
            "FROM employees " +
            "WHERE LOWER(name) LIKE ? OR LOWER(email) LIKE ? OR LOWER(department) LIKE ? OR LOWER(role) LIKE ? " +
            "ORDER BY id ASC";

    private static final String UPDATE_SQL =
            "UPDATE employees SET name = ?, email = ?, department = ?, role = ? WHERE id = ?";

    private static final String DELETE_SQL =
            "DELETE FROM employees WHERE id = ?";

    private static final String EXISTS_BY_ID_SQL =
            "SELECT 1 FROM employees WHERE id = ?";

    private static final String REASSIGN_TASKS_SQL =
            "UPDATE tasks SET employee_id = ? WHERE employee_id = ?";

    private final DatabaseConnection databaseConnection;

    public JdbcEmployeeRepository(DatabaseConnection databaseConnection) {
        this.databaseConnection = databaseConnection;
    }

    @Override
    public Employee save(Employee employee) {
        try (Connection connection = databaseConnection.openConnection();
             PreparedStatement statement = connection.prepareStatement(INSERT_SQL, Statement.RETURN_GENERATED_KEYS)) {

            statement.setString(1, employee.getName());
            statement.setString(2, employee.getEmail());
            statement.setString(3, employee.getDepartment());
            statement.setString(4, employee.getRole());

            int affectedRows = statement.executeUpdate();
            if (affectedRows == 0) {
                throw new DatabaseException(
                        "Employee could not be saved.",
                        "The database inserted 0 rows. Check table schema and user permissions."
                );
            }

            try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    employee.setId(generatedKeys.getInt(1));
                }
            }

            // Re-read the row so created_at populated by MySQL is included
            return findById(employee.getId()).orElse(employee);

        } catch (SQLException exception) {
            throw DatabaseErrorTranslator.translate("Saving employee", exception);
        }
    }

    @Override
    public Optional<Employee> findById(int employeeId) {
        try (Connection connection = databaseConnection.openConnection();
             PreparedStatement statement = connection.prepareStatement(SELECT_BY_ID_SQL)) {

            statement.setInt(1, employeeId);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(mapRowToEmployee(resultSet));
                }
                return Optional.empty();
            }

        } catch (SQLException exception) {
            throw DatabaseErrorTranslator.translate("Finding employee by ID", exception);
        }
    }

    @Override
    public Optional<Employee> findByEmail(String email) {
        try (Connection connection = databaseConnection.openConnection();
             PreparedStatement statement = connection.prepareStatement(SELECT_BY_EMAIL_SQL)) {

            statement.setString(1, email);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(mapRowToEmployee(resultSet));
                }
                return Optional.empty();
            }

        } catch (SQLException exception) {
            throw DatabaseErrorTranslator.translate("Finding employee by email", exception);
        }
    }

    @Override
    public List<Employee> findAll() {
        List<Employee> employees = new ArrayList<>();

        try (Connection connection = databaseConnection.openConnection();
             PreparedStatement statement = connection.prepareStatement(SELECT_ALL_SQL);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                employees.add(mapRowToEmployee(resultSet));
            }
            return employees;

        } catch (SQLException exception) {
            throw DatabaseErrorTranslator.translate("Listing employees", exception);
        }
    }

    @Override
    public List<Employee> search(String keyword) {
        List<Employee> employees = new ArrayList<>();
        // Wildcards are bound as a parameter instead of concatenated into SQL
        String pattern = "%" + keyword.trim().toLowerCase() + "%";

        try (Connection connection = databaseConnection.openConnection();
             PreparedStatement statement = connection.prepareStatement(SEARCH_SQL)) {

            statement.setString(1, pattern);
            statement.setString(2, pattern);
            statement.setString(3, pattern);
            statement.setString(4, pattern);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    employees.add(mapRowToEmployee(resultSet));
                }
            }
            return employees;

        } catch (SQLException exception) {
            throw DatabaseErrorTranslator.translate("Searching employees", exception);
        }
    }

    @Override
    public boolean update(Employee employee) {
        try (Connection connection = databaseConnection.openConnection();
             PreparedStatement statement = connection.prepareStatement(UPDATE_SQL)) {

            statement.setString(1, employee.getName());
            statement.setString(2, employee.getEmail());
            statement.setString(3, employee.getDepartment());
            statement.setString(4, employee.getRole());
            statement.setInt(5, employee.getId());

            return statement.executeUpdate() > 0;

        } catch (SQLException exception) {
            throw DatabaseErrorTranslator.translate("Updating employee", exception);
        }
    }

    @Override
    public boolean deleteById(int employeeId) {
        try (Connection connection = databaseConnection.openConnection();
             PreparedStatement statement = connection.prepareStatement(DELETE_SQL)) {

            statement.setInt(1, employeeId);
            return statement.executeUpdate() > 0;

        } catch (SQLException exception) {
            throw DatabaseErrorTranslator.translate("Deleting employee", exception);
        }
    }

    @Override
    public boolean existsById(int employeeId) {
        try (Connection connection = databaseConnection.openConnection();
             PreparedStatement statement = connection.prepareStatement(EXISTS_BY_ID_SQL)) {

            statement.setInt(1, employeeId);

            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next();
            }

        } catch (SQLException exception) {
            throw DatabaseErrorTranslator.translate("Checking employee existence", exception);
        }
    }

    /**
     * Reassigns tasks and deletes the employee inside one transaction.
     * Kept outside try-with-resources so catch blocks can call rollback()
     * before finally resets autoCommit and closes the connection.
     */
    @Override
    public int deleteAndReassignTasks(int employeeIdToDelete, int targetEmployeeId) {
        Connection connection = null;
        try {
            connection = databaseConnection.openConnection();
            connection.setAutoCommit(false);

            if (!existsInConnection(connection, targetEmployeeId)) {
                throw new NotFoundException("Target employee ID " + targetEmployeeId + " was not found.");
            }

            int reassignedCount;
            try (PreparedStatement reassignStatement = connection.prepareStatement(REASSIGN_TASKS_SQL)) {
                reassignStatement.setInt(1, targetEmployeeId);
                reassignStatement.setInt(2, employeeIdToDelete);
                reassignedCount = reassignStatement.executeUpdate();
            }

            int deletedRows;
            try (PreparedStatement deleteStatement = connection.prepareStatement(DELETE_SQL)) {
                deleteStatement.setInt(1, employeeIdToDelete);
                deletedRows = deleteStatement.executeUpdate();
            }

            if (deletedRows == 0) {
                throw new NotFoundException("Employee ID " + employeeIdToDelete + " was not found for deletion.");
            }

            connection.commit();
            return reassignedCount;

        } catch (NotFoundException notFoundException) {
            rollbackSafely(connection);
            throw notFoundException;
        } catch (SQLException sqlException) {
            rollbackSafely(connection);
            throw DatabaseErrorTranslator.translate("Reassigning tasks and deleting employee", sqlException);
        } catch (RuntimeException runtimeException) {
            rollbackSafely(connection);
            throw runtimeException;
        } finally {
            if (connection != null) {
                try {
                    connection.setAutoCommit(true);
                } catch (SQLException ignored) {
                    // Nothing useful to do while closing out
                }
                DatabaseConnection.closeQuietly(connection);
            }
        }
    }

    private boolean existsInConnection(Connection connection, int employeeId) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(EXISTS_BY_ID_SQL)) {
            statement.setInt(1, employeeId);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next();
            }
        }
    }

    private void rollbackSafely(Connection connection) {
        if (connection == null) {
            return;
        }
        try {
            connection.rollback();
        } catch (SQLException ignored) {
            // Preserve the original failure that triggered the rollback
        }
    }

    private Employee mapRowToEmployee(ResultSet resultSet) throws SQLException {
        Timestamp createdAtTimestamp = resultSet.getTimestamp("created_at");
        LocalDateTime createdAt = createdAtTimestamp != null ? createdAtTimestamp.toLocalDateTime() : null;

        return new Employee(
                resultSet.getInt("id"),
                resultSet.getString("name"),
                resultSet.getString("email"),
                resultSet.getString("department"),
                resultSet.getString("role"),
                createdAt
        );
    }
}
