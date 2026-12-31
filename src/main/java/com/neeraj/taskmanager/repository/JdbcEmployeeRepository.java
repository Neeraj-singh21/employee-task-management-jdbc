// Author: Neeraj Singh
// Project 2: Employee Task Management System (JDBC + MySQL 8)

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
 * JdbcEmployeeRepository - EmployeeRepository interface ka asli JDBC + MySQL implementation.
 *
 * Khas baatein:
 * 1. Har query me PreparedStatement use hota hai (kabhi string jod kar SQL nahi banate!).
 * 2. INSERT ke baad getGeneratedKeys() se database ki banayi hui ID wapas laate hain.
 * 3. Search SQL me (LOWER + LIKE) hota hai, Java me poori list laakar filter nahi karte.
 * 4. deleteAndReassignTasks() me real JDBC Transaction (commit / rollback) dikhaya gaya hai.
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
        // try-with-resources: Connection aur PreparedStatement dono automatic band honge.
        // Statement.RETURN_GENERATED_KEYS batata hai ki INSERT ke baad auto-increment ID wapas chahiye.
        try (Connection connection = databaseConnection.openConnection();
             PreparedStatement statement = connection.prepareStatement(INSERT_SQL, Statement.RETURN_GENERATED_KEYS)) {

            statement.setString(1, employee.getName());
            statement.setString(2, employee.getEmail());
            statement.setString(3, employee.getDepartment());
            statement.setString(4, employee.getRole());

            int affectedRows = statement.executeUpdate();
            if (affectedRows == 0) {
                throw new DatabaseException(
                        "Employee save nahi ho paya.",
                        "Database ne 0 rows insert ki. Schema aur permissions check karo."
                );
            }

            // Database se auto-generated ID wapas nikalna
            try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    employee.setId(generatedKeys.getInt(1));
                }
            }

            // created_at aur exact saved record wapas padh lete hain
            return findById(employee.getId()).orElse(employee);

        } catch (SQLException exception) {
            throw DatabaseErrorTranslator.translate("Employee save karna", exception);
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
            throw DatabaseErrorTranslator.translate("Employee ID se dhoondhna", exception);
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
            throw DatabaseErrorTranslator.translate("Employee email se dhoondhna", exception);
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
            throw DatabaseErrorTranslator.translate("Saare employees laana", exception);
        }
    }

    @Override
    public List<Employee> search(String keyword) {
        List<Employee> employees = new ArrayList<>();
        // %keyword% ka matlab: beech me kahin bhi ye word aaye to match karo.
        // PreparedStatement parameter me wildcard lagate hain - string jodkar SQL kabhi nahi banate!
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
            throw DatabaseErrorTranslator.translate("Employee search karna", exception);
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

            int affectedRows = statement.executeUpdate();
            return affectedRows > 0;

        } catch (SQLException exception) {
            throw DatabaseErrorTranslator.translate("Employee update karna", exception);
        }
    }

    @Override
    public boolean deleteById(int employeeId) {
        try (Connection connection = databaseConnection.openConnection();
             PreparedStatement statement = connection.prepareStatement(DELETE_SQL)) {

            statement.setInt(1, employeeId);
            int affectedRows = statement.executeUpdate();
            return affectedRows > 0;

        } catch (SQLException exception) {
            throw DatabaseErrorTranslator.translate("Employee delete karna", exception);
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
            throw DatabaseErrorTranslator.translate("Employee existence check karna", exception);
        }
    }

    /**
     * REAL JDBC TRANSACTION DEMO:
     * Maan lo Employee #2 ko company chhodni hai aur uske 2 tasks Employee #1 ko dene hain.
     *
     * Socho agar Query 1 (tasks transfer) chal gayi aur Query 2 (employee delete) fail ho gayi:
     * To aadha kaam hoga aur data bigad jayega!
     *
     * Isliye hum autoCommit BAND (false) kar dete hain:
     * - Sab kuch sahi chala -> connection.commit()  (dono changes permanent save!)
     * - Kuch bhi fail hua   -> connection.rollback() (dono changes undo, pehle jaisa safe!)
     */
    @Override
    public int deleteAndReassignTasks(int employeeIdToDelete, int targetEmployeeId) {
        Connection connection = null;
        try {
            connection = databaseConnection.openConnection();
            // Step 1: Transaction shuru - ab queries turant permanent save nahi hongi.
            connection.setAutoCommit(false);

            // Step 2: Check karo ki jis employee ko tasks dene hain, wo sach me exist karta hai.
            if (!existsInConnection(connection, targetEmployeeId)) {
                throw new NotFoundException("Target Employee ID " + targetEmployeeId + " database me nahi mila.");
            }

            // Step 3 (Query A): Saare tasks purane employee se naye employee ko transfer karo.
            int reassignedCount;
            try (PreparedStatement reassignStatement = connection.prepareStatement(REASSIGN_TASKS_SQL)) {
                reassignStatement.setInt(1, targetEmployeeId);
                reassignStatement.setInt(2, employeeIdToDelete);
                reassignedCount = reassignStatement.executeUpdate();
            }

            // Step 4 (Query B): Ab purane employee ko delete karo.
            int deletedRows;
            try (PreparedStatement deleteStatement = connection.prepareStatement(DELETE_SQL)) {
                deleteStatement.setInt(1, employeeIdToDelete);
                deletedRows = deleteStatement.executeUpdate();
            }

            if (deletedRows == 0) {
                throw new NotFoundException("Delete karne wala Employee ID " + employeeIdToDelete + " nahi mila.");
            }

            // Step 5: Dono queries safal! Ab permanently COMMIT kar do.
            connection.commit();
            return reassignedCount;

        } catch (NotFoundException notFoundException) {
            // Agar target ya source employee nahi mila to pehli query (reassign) ko bhi ROLLBACK karo!
            rollbackSafely(connection);
            throw notFoundException;
        } catch (SQLException sqlException) {
            rollbackSafely(connection);
            throw DatabaseErrorTranslator.translate("Tasks transfer aur employee delete (Transaction)", sqlException);
        } catch (RuntimeException runtimeException) {
            rollbackSafely(connection);
            throw runtimeException;
        } finally {
            // Connection close karne se pehle autoCommit wapas true set karna achhi aadat hai.
            if (connection != null) {
                try {
                    connection.setAutoCommit(true);
                } catch (SQLException ignored) {
                    // Closing ke waqt ignore kar sakte hain.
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
            // Original error ko hide nahi hone dena hai.
        }
    }

    /**
     * ResultSet ki ek row ko Employee Java object me badalne wala helper method.
     * Ek hi jagah mapping rakhne se repeat code khatam hota hai.
     */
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
