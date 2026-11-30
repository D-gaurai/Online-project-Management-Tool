package com.projectmanager.backend.service.impl;

import com.projectmanager.backend.entity.Task;
import com.projectmanager.backend.entity.User;
import com.projectmanager.backend.exception.DataExportException;
import com.projectmanager.backend.exception.DatabaseStreamException;
import com.projectmanager.backend.exception.ProjectNotFoundException;
import com.projectmanager.backend.repository.ProjectRepository;
import com.projectmanager.backend.repository.TaskRepository;
import com.projectmanager.backend.security.CurrentUserProvider;
import com.projectmanager.backend.service.DataExportService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.sql.DataSource;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.stream.Stream;

/**
 * Service implementation for streaming data exports and JDBC operations.
 * Uses try-with-resources to ensure database cursors and I/O streams
 * are automatically closed, preventing memory and connection leaks.
 */
@Service
public class DataExportServiceImpl implements DataExportService {

    private static final Logger log = LoggerFactory.getLogger(DataExportServiceImpl.class);

    private final TaskRepository taskRepository;
    private final ProjectRepository projectRepository;
    private final CurrentUserProvider currentUserProvider;
    private final DataSource dataSource;

    public DataExportServiceImpl(TaskRepository taskRepository,
                                 ProjectRepository projectRepository,
                                 CurrentUserProvider currentUserProvider,
                                 DataSource dataSource) {
        this.taskRepository = taskRepository;
        this.projectRepository = projectRepository;
        this.currentUserProvider = currentUserProvider;
        this.dataSource = dataSource;
    }

    /**
     * Streams project tasks directly to CSV without buffering all rows in memory.
     * try-with-resources guarantees closure of writers and database cursor stream.
     */
    @Override
    @Transactional(readOnly = true)
    public void exportProjectTasksToCsv(Long projectId, OutputStream outputStream) {
        if (!projectRepository.existsById(projectId)) {
            throw new ProjectNotFoundException(projectId);
        }

        log.info("Starting safe CSV stream export for project ID: {}", projectId);

        // try-with-resources automatically closes writers and active DB cursor stream
        try (OutputStreamWriter osw = new OutputStreamWriter(outputStream, StandardCharsets.UTF_8);
             BufferedWriter bw = new BufferedWriter(osw);
             PrintWriter writer = new PrintWriter(bw);
             Stream<Task> taskStream = taskRepository.streamAllByProjectId(projectId)) {

            // CSV Header
            writer.println("Task ID,Title,Description,Status,Priority,Deadline,Assigned To,Created At");

            // Stream rows directly from database cursor
            taskStream.forEach(task -> {
                String assignedTo = task.getAssignedTo() != null ? task.getAssignedTo().getName() : "Unassigned";
                String deadline = task.getDeadline() != null ? task.getDeadline().toString() : "";
                String createdAt = task.getCreatedAt() != null ? task.getCreatedAt().toString() : "";

                writer.printf("%d,\"%s\",\"%s\",%s,%s,%s,\"%s\",%s%n",
                        task.getId(),
                        escapeCsv(task.getTitle()),
                        escapeCsv(task.getDescription()),
                        task.getStatus().name(),
                        task.getPriority().name(),
                        deadline,
                        escapeCsv(assignedTo),
                        createdAt
                );
            });

            writer.flush();
            log.info("CSV stream export finished successfully for project ID: {}", projectId);

        } catch (IOException e) {
            log.error("IO stream error during project CSV export: {}", e.getMessage(), e);
            throw new DataExportException("Failed to stream project tasks to CSV: " + e.getMessage(), e);
        }
    }

    /**
     * Streams tasks assigned to the current user as CSV using try-with-resources.
     */
    @Override
    @Transactional(readOnly = true)
    public void exportMyTasksToCsv(OutputStream outputStream) {
        User currentUser = currentUserProvider.getCurrentUser();
        log.info("Starting safe user CSV stream export for user ID: {}", currentUser.getId());

        try (OutputStreamWriter osw = new OutputStreamWriter(outputStream, StandardCharsets.UTF_8);
             BufferedWriter bw = new BufferedWriter(osw);
             PrintWriter writer = new PrintWriter(bw);
             Stream<Task> taskStream = taskRepository.streamAllByAssignedToId(currentUser.getId())) {

            writer.println("Task ID,Project,Title,Description,Status,Priority,Deadline,Created At");

            taskStream.forEach(task -> {
                String projectName = task.getProject() != null ? task.getProject().getName() : "N/A";
                String deadline = task.getDeadline() != null ? task.getDeadline().toString() : "";
                String createdAt = task.getCreatedAt() != null ? task.getCreatedAt().toString() : "";

                writer.printf("%d,\"%s\",\"%s\",\"%s\",%s,%s,%s,%s%n",
                        task.getId(),
                        escapeCsv(projectName),
                        escapeCsv(task.getTitle()),
                        escapeCsv(task.getDescription()),
                        task.getStatus().name(),
                        task.getPriority().name(),
                        deadline,
                        createdAt
                );
            });

            writer.flush();
            log.info("User tasks CSV export finished successfully for user ID: {}", currentUser.getId());

        } catch (IOException e) {
            log.error("IO stream error during user tasks CSV export: {}", e.getMessage(), e);
            throw new DataExportException("Failed to stream user tasks to CSV: " + e.getMessage(), e);
        }
    }

    /**
     * Executes safe JDBC count query using try-with-resources to release
     * Connection, PreparedStatement, and ResultSet back to the connection pool.
     */
    @Override
    public long countTasksViaSafeJdbcStream(Long projectId) {
        String sql = "SELECT COUNT(*) AS total_count FROM tasks WHERE project_id = ?";

        try (Connection connection = dataSource.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql)) {

            preparedStatement.setLong(1, projectId);

            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getLong("total_count");
                }
                return 0L;
            }

        } catch (SQLException e) {
            log.error("Database streaming error during safe JDBC count: {}", e.getMessage(), e);
            throw new DatabaseStreamException("Safe database stream query failed: " + e.getMessage(), e);
        }
    }

    // Helper method to escape double quotes according to RFC 4180 CSV standard
    private String escapeCsv(String input) {
        if (input == null) {
            return "";
        }
        return input.replace("\"", "\"\"");
    }
}
