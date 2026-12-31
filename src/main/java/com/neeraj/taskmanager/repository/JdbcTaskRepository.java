// Author: Neeraj Singh
// Project 2: Employee Task Management System (JDBC + MySQL 8)

package com.neeraj.taskmanager.repository;

import com.neeraj.taskmanager.config.DatabaseConnection;
import com.neeraj.taskmanager.config.DatabaseErrorTranslator;
import com.neeraj.taskmanager.exception.DatabaseException;
import com.neeraj.taskmanager.model.DashboardSummary;
import com.neeraj.taskmanager.model.Priority;
import com.neeraj.taskmanager.model.TaskItem;
import com.neeraj.taskmanager.model.TaskStatus;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * JdbcTaskRepository - TaskRepository interface ka asli JDBC + MySQL implementation.
 *
 * Khas baatein:
 * 1. Task ki list me employee ka naam SQL INNER JOIN se aata hai.
 * 2. Search/Filter SQL WHERE + LIKE + dynamic safe PreparedStatement parameters se hota hai.
 * 3. Dashboard ke saare numbers SQL COUNT aur GROUP BY queries se aate hain (Java loop se nahi).
 */
public class JdbcTaskRepository implements TaskRepository {

    // Base SELECT query: tasks aur employees ko JOIN karke employee ka naam saath me laati hai.
    private static final String BASE_SELECT_WITH_JOIN_SQL =
            "SELECT t.id, t.title, t.description, t.employee_id, e.name AS employee_name, " +
            "t.priority, t.status, t.due_date, t.created_at " +
            "FROM tasks t " +
            "INNER JOIN employees e ON t.employee_id = e.id ";

    private static final String INSERT_SQL =
            "INSERT INTO tasks (title, description, employee_id, priority, status, due_date) " +
            "VALUES (?, ?, ?, ?, ?, ?)";

    private static final String SELECT_BY_ID_SQL =
            BASE_SELECT_WITH_JOIN_SQL + "WHERE t.id = ?";

    private static final String SELECT_ALL_SQL =
            BASE_SELECT_WITH_JOIN_SQL + "ORDER BY t.due_date ASC, t.id ASC";

    private static final String UPDATE_SQL =
            "UPDATE tasks SET title = ?, description = ?, employee_id = ?, priority = ?, status = ?, due_date = ? " +
            "WHERE id = ?";

    private static final String UPDATE_STATUS_SQL =
            "UPDATE tasks SET status = ? WHERE id = ?";

    private static final String DELETE_SQL =
            "DELETE FROM tasks WHERE id = ?";

    private static final String COUNT_BY_EMPLOYEE_SQL =
            "SELECT COUNT(*) AS task_count FROM tasks WHERE employee_id = ?";

    // Dashboard SQL Queries (saari ginti database karega!)
    private static final String COUNT_EMPLOYEES_SQL =
            "SELECT COUNT(*) AS total FROM employees";

    private static final String COUNT_TASKS_SQL =
            "SELECT COUNT(*) AS total FROM tasks";

    private static final String COUNT_OVERDUE_TASKS_SQL =
            "SELECT COUNT(*) AS total FROM tasks WHERE status <> 'DONE' AND due_date < CURRENT_DATE";

    private static final String COUNT_BY_STATUS_SQL =
            "SELECT status, COUNT(*) AS total FROM tasks GROUP BY status";

    private static final String COUNT_BY_PRIORITY_SQL =
            "SELECT priority, COUNT(*) AS total FROM tasks GROUP BY priority";

    private static final String COUNT_BY_EMPLOYEE_GROUP_SQL =
            "SELECT e.name AS employee_name, COUNT(t.id) AS total " +
            "FROM employees e " +
            "LEFT JOIN tasks t ON e.id = t.employee_id " +
            "GROUP BY e.id, e.name " +
            "ORDER BY total DESC, e.name ASC";

    private final DatabaseConnection databaseConnection;

    public JdbcTaskRepository(DatabaseConnection databaseConnection) {
        this.databaseConnection = databaseConnection;
    }

    @Override
    public TaskItem save(TaskItem task) {
        try (Connection connection = databaseConnection.openConnection();
             PreparedStatement statement = connection.prepareStatement(INSERT_SQL, Statement.RETURN_GENERATED_KEYS)) {

            statement.setString(1, task.getTitle());
            statement.setString(2, task.getDescription());
            statement.setInt(3, task.getEmployeeId());
            statement.setString(4, task.getPriority().name());
            statement.setString(5, task.getStatus().name());
            statement.setDate(6, Date.valueOf(task.getDueDate()));

            int affectedRows = statement.executeUpdate();
            if (affectedRows == 0) {
                throw new DatabaseException(
                        "Task save nahi ho paya.",
                        "Database ne 0 rows insert ki. Schema aur foreign key check karo."
                );
            }

            try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    task.setId(generatedKeys.getInt(1));
                }
            }

            // JOIN ke saath wapas padhte hain taaki employeeName aur createdAt dono mil jayein.
            return findById(task.getId()).orElse(task);

        } catch (SQLException exception) {
            throw DatabaseErrorTranslator.translate("Task save karna", exception);
        }
    }

    @Override
    public Optional<TaskItem> findById(int taskId) {
        try (Connection connection = databaseConnection.openConnection();
             PreparedStatement statement = connection.prepareStatement(SELECT_BY_ID_SQL)) {

            statement.setInt(1, taskId);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(mapRowToTask(resultSet));
                }
                return Optional.empty();
            }

        } catch (SQLException exception) {
            throw DatabaseErrorTranslator.translate("Task ID se dhoondhna", exception);
        }
    }

    @Override
    public List<TaskItem> findAll() {
        List<TaskItem> tasks = new ArrayList<>();

        try (Connection connection = databaseConnection.openConnection();
             PreparedStatement statement = connection.prepareStatement(SELECT_ALL_SQL);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                tasks.add(mapRowToTask(resultSet));
            }
            return tasks;

        } catch (SQLException exception) {
            throw DatabaseErrorTranslator.translate("Saare tasks laana", exception);
        }
    }

    /**
     * Safe dynamic SQL filter:
     * SQL string me SIRF fixed condition fragments (aur '?' placeholders) jodte hain.
     * User ki value kabhi bhi SQL string me directly nahi jodi jati - wo parameters list se
     * PreparedStatement.setObject(...) me jaati hai. Isliye SQL injection impossible hai!
     */
    @Override
    public List<TaskItem> searchAndFilter(String keyword, TaskStatus status, Priority priority, Integer employeeId) {
        StringBuilder sqlBuilder = new StringBuilder(BASE_SELECT_WITH_JOIN_SQL);
        sqlBuilder.append("WHERE 1 = 1 ");

        List<Object> parameters = new ArrayList<>();

        if (keyword != null && !keyword.trim().isEmpty()) {
            String pattern = "%" + keyword.trim().toLowerCase() + "%";
            sqlBuilder.append("AND (LOWER(t.title) LIKE ? OR LOWER(t.description) LIKE ? OR LOWER(e.name) LIKE ?) ");
            parameters.add(pattern);
            parameters.add(pattern);
            parameters.add(pattern);
        }

        if (status != null) {
            sqlBuilder.append("AND t.status = ? ");
            parameters.add(status.name());
        }

        if (priority != null) {
            sqlBuilder.append("AND t.priority = ? ");
            parameters.add(priority.name());
        }

        if (employeeId != null) {
            sqlBuilder.append("AND t.employee_id = ? ");
            parameters.add(employeeId);
        }

        sqlBuilder.append("ORDER BY t.due_date ASC, t.id ASC");

        List<TaskItem> tasks = new ArrayList<>();

        try (Connection connection = databaseConnection.openConnection();
             PreparedStatement statement = connection.prepareStatement(sqlBuilder.toString())) {

            for (int index = 0; index < parameters.size(); index++) {
                statement.setObject(index + 1, parameters.get(index));
            }

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    tasks.add(mapRowToTask(resultSet));
                }
            }
            return tasks;

        } catch (SQLException exception) {
            throw DatabaseErrorTranslator.translate("Tasks search/filter karna", exception);
        }
    }

    @Override
    public boolean update(TaskItem task) {
        try (Connection connection = databaseConnection.openConnection();
             PreparedStatement statement = connection.prepareStatement(UPDATE_SQL)) {

            statement.setString(1, task.getTitle());
            statement.setString(2, task.getDescription());
            statement.setInt(3, task.getEmployeeId());
            statement.setString(4, task.getPriority().name());
            statement.setString(5, task.getStatus().name());
            statement.setDate(6, Date.valueOf(task.getDueDate()));
            statement.setInt(7, task.getId());

            int affectedRows = statement.executeUpdate();
            return affectedRows > 0;

        } catch (SQLException exception) {
            throw DatabaseErrorTranslator.translate("Task update karna", exception);
        }
    }

    @Override
    public boolean updateStatus(int taskId, TaskStatus newStatus) {
        try (Connection connection = databaseConnection.openConnection();
             PreparedStatement statement = connection.prepareStatement(UPDATE_STATUS_SQL)) {

            statement.setString(1, newStatus.name());
            statement.setInt(2, taskId);

            int affectedRows = statement.executeUpdate();
            return affectedRows > 0;

        } catch (SQLException exception) {
            throw DatabaseErrorTranslator.translate("Task status update karna", exception);
        }
    }

    @Override
    public boolean deleteById(int taskId) {
        try (Connection connection = databaseConnection.openConnection();
             PreparedStatement statement = connection.prepareStatement(DELETE_SQL)) {

            statement.setInt(1, taskId);
            int affectedRows = statement.executeUpdate();
            return affectedRows > 0;

        } catch (SQLException exception) {
            throw DatabaseErrorTranslator.translate("Task delete karna", exception);
        }
    }

    @Override
    public int countByEmployeeId(int employeeId) {
        try (Connection connection = databaseConnection.openConnection();
             PreparedStatement statement = connection.prepareStatement(COUNT_BY_EMPLOYEE_SQL)) {

            statement.setInt(1, employeeId);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getInt("task_count");
                }
                return 0;
            }

        } catch (SQLException exception) {
            throw DatabaseErrorTranslator.translate("Employee ke tasks count karna", exception);
        }
    }

    /**
     * Dashboard ke saare numbers SQL COUNT aur GROUP BY se nikalta hai.
     * Ek hi connection open karke saari chhoti summary queries chalate hain taaki fast rahe.
     */
    @Override
    public DashboardSummary getDashboardSummary() {
        try (Connection connection = databaseConnection.openConnection()) {
            int totalEmployees = querySingleInt(connection, COUNT_EMPLOYEES_SQL);
            int totalTasks = querySingleInt(connection, COUNT_TASKS_SQL);
            int overdueTasks = querySingleInt(connection, COUNT_OVERDUE_TASKS_SQL);

            // Har status ke liye default 0 rakhte hain taaki agar koi status empty ho to bhi 0 dikhe.
            Map<TaskStatus, Integer> countByStatus = new EnumMap<>(TaskStatus.class);
            for (TaskStatus status : TaskStatus.values()) {
                countByStatus.put(status, 0);
            }
            try (PreparedStatement statement = connection.prepareStatement(COUNT_BY_STATUS_SQL);
                 ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    TaskStatus status = TaskStatus.valueOf(resultSet.getString("status"));
                    countByStatus.put(status, resultSet.getInt("total"));
                }
            }

            // Har priority ke liye default 0
            Map<Priority, Integer> countByPriority = new EnumMap<>(Priority.class);
            for (Priority priority : Priority.values()) {
                countByPriority.put(priority, 0);
            }
            try (PreparedStatement statement = connection.prepareStatement(COUNT_BY_PRIORITY_SQL);
                 ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    Priority priority = Priority.valueOf(resultSet.getString("priority"));
                    countByPriority.put(priority, resultSet.getInt("total"));
                }
            }

            // LEFT JOIN isliye taaki jis employee ke 0 task hain wo bhi dashboard me dikhe!
            Map<String, Integer> countByEmployee = new LinkedHashMap<>();
            try (PreparedStatement statement = connection.prepareStatement(COUNT_BY_EMPLOYEE_GROUP_SQL);
                 ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    countByEmployee.put(resultSet.getString("employee_name"), resultSet.getInt("total"));
                }
            }

            return new DashboardSummary(
                    totalEmployees,
                    totalTasks,
                    overdueTasks,
                    countByStatus,
                    countByPriority,
                    countByEmployee
            );

        } catch (SQLException exception) {
            throw DatabaseErrorTranslator.translate("Dashboard summary banana", exception);
        }
    }

    private int querySingleInt(Connection connection, String sql) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            if (resultSet.next()) {
                return resultSet.getInt("total");
            }
            return 0;
        }
    }

    private TaskItem mapRowToTask(ResultSet resultSet) throws SQLException {
        Date sqlDueDate = resultSet.getDate("due_date");
        LocalDate dueDate = sqlDueDate != null ? sqlDueDate.toLocalDate() : null;

        Timestamp createdAtTimestamp = resultSet.getTimestamp("created_at");
        LocalDateTime createdAt = createdAtTimestamp != null ? createdAtTimestamp.toLocalDateTime() : null;

        return new TaskItem(
                resultSet.getInt("id"),
                resultSet.getString("title"),
                resultSet.getString("description"),
                resultSet.getInt("employee_id"),
                resultSet.getString("employee_name"),
                Priority.valueOf(resultSet.getString("priority")),
                TaskStatus.valueOf(resultSet.getString("status")),
                dueDate,
                createdAt
        );
    }
}
