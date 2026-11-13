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
 * Concrete implementation of DataExportService interface.
 * Implements strict try-with-resources for all IO Streams, Writer buffers,
 * database Streams, and JDBC database connections to eliminate all resource
 * and connection pool leaks.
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
     * Exports project tasks as CSV using try-with-resources.
     * Encloses both the character writers and the Spring Data JPA database Stream
     * inside try-with-resources, ensuring both the HTTP stream and the underlying
     * database cursor/connection are reliably closed.
     */
    @Override
    @Transactional(readOnly = true)
    public void exportProjectTasksToCsv(Long projectId, OutputStream outputStream) {
        if (!projectRepository.existsById(projectId)) {
            throw new ProjectNotFoundException(projectId);
        }

        log.info("Initiating resource-safe CSV stream export for project ID: {}", projectId);

        // Try-with-resources guarantees automatic closure of writers and the database stream cursor
        try (OutputStreamWriter osw = new OutputStreamWriter(outputStream, StandardCharsets.UTF_8);
             BufferedWriter bw = new BufferedWriter(osw);
             PrintWriter writer = new PrintWriter(bw);
             Stream<Task> taskStream = taskRepository.streamAllByProjectId(projectId)) {

            // Write CSV Header
            writer.println("Task ID,Title,Description,Status,Priority,Deadline,Assigned To,Created At");

            // Process database records in streaming fashion (constant O(1) memory footprint)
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
            log.info("CSV stream export completed successfully for project ID: {}", projectId);

        } catch (IOException e) {
            log.error("IO stream error during project CSV export: {}", e.getMessage(), e);
            throw new DataExportException("Failed to stream project tasks to CSV: " + e.getMessage(), e);
        }
    }

    /**
     * Streams all tasks assigned to the current user into CSV format.
     * Employs try-with-resources to prevent memory accumulation and cursor leaks.
     */
    @Override
    @Transactional(readOnly = true)
    public void exportMyTasksToCsv(OutputStream outputStream) {
        User currentUser = currentUserProvider.getCurrentUser();
        log.info("Initiating resource-safe CSV stream export for user ID: {}", currentUser.getId());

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
            log.info("CSV stream export completed successfully for user ID: {}", currentUser.getId());

        } catch (IOException e) {
            log.error("IO stream error during user tasks CSV export: {}", e.getMessage(), e);
            throw new DataExportException("Failed to stream user tasks to CSV: " + e.getMessage(), e);
        }
    }

    /**
     * Demonstrates low-level JDBC database operations using try-with-resources
     * for Connection, PreparedStatement, and ResultSet.
     * Guarantees zero connection or statement leaks.
     */
    @Override
    public long countTasksViaSafeJdbcStream(Long projectId) {
        String sql = "SELECT COUNT(*) AS total_count FROM tasks WHERE project_id = ?";

        // Try-with-resources automatically closes Connection, PreparedStatement, and ResultSet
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

    private String escapeCsv(String input) {
        if (input == null) {
            return "";
        }
        return input.replace("\"", "\"\"");
    }
}
