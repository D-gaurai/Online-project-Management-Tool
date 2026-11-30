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
 * [Student Academic Note - Resource Leak Prevention using Try-With-Resources]:
 * This class implements DataExportService to handle IO streams and database streaming.
 *
 * Why try-with-resources is critical here:
 * 1. Java streams (OutputStreamWriter, BufferedWriter, PrintWriter) wrap native OS file descriptors
 *    and network sockets. If not closed, they cause operating system resource leaks.
 * 2. Spring Data JPA `Stream<Task>` opens an active JDBC cursor connection. Unlike regular collections
 *    (like List), a Stream keeps the database connection open until closed. Wrapping it in
 *    try-with-resources ensures the connection is promptly returned to the HikariCP pool.
 * 3. In low-level JDBC queries, Connection, PreparedStatement, and ResultSet implement AutoCloseable.
 *    Using try-with-resources guarantees they are released even if an unhandled SQLException occurs.
 */
@Service
public class DataExportServiceImpl implements DataExportService {

    private static final Logger log = LoggerFactory.getLogger(DataExportServiceImpl.class);

    private final TaskRepository taskRepository;
    private final ProjectRepository projectRepository;
    private final CurrentUserProvider currentUserProvider;
    private final DataSource dataSource;

    // Constructor-based Dependency Injection (best practice in Spring Boot)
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
     * [Student Note]: Streams project tasks directly to CSV without loading everything into memory.
     * We use try-with-resources to automatically close:
     * - OutputStreamWriter (character encoding)
     * - BufferedWriter (IO buffering for performance)
     * - PrintWriter (formatted printing)
     * - Stream<Task> (database cursor connection)
     */
    @Override
    @Transactional(readOnly = true)
    public void exportProjectTasksToCsv(Long projectId, OutputStream outputStream) {
        // Step 1: Validate entity existence using domain-specific exception
        if (!projectRepository.existsById(projectId)) {
            throw new ProjectNotFoundException(projectId);
        }

        log.info("Starting safe CSV stream export for project ID: {}", projectId);

        // [Try-With-Resources Block]: All 4 resources in parenthesis implement AutoCloseable
        // and are automatically closed in reverse order when the block exits.
        try (OutputStreamWriter osw = new OutputStreamWriter(outputStream, StandardCharsets.UTF_8);
             BufferedWriter bw = new BufferedWriter(osw);
             PrintWriter writer = new PrintWriter(bw);
             Stream<Task> taskStream = taskRepository.streamAllByProjectId(projectId)) {

            // Step 2: Write standard CSV header
            writer.println("Task ID,Title,Description,Status,Priority,Deadline,Assigned To,Created At");

            // Step 3: Stream each task record directly to the client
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

            // Step 4: Flush buffered bytes to the client
            writer.flush();
            log.info("CSV stream export finished successfully for project ID: {}", projectId);

        } catch (IOException e) {
            // [Student Note]: Wrap checked IOException in domain-specific DataExportException
            // so GlobalExceptionHandler returns clean HTTP 500 response.
            log.error("IO stream error during project CSV export: {}", e.getMessage(), e);
            throw new DataExportException("Failed to stream project tasks to CSV: " + e.getMessage(), e);
        }
    }

    /**
     * [Student Note]: Streams tasks assigned to the current user as CSV.
     * Demonstrates try-with-resources for user-scoped database stream.
     */
    @Override
    @Transactional(readOnly = true)
    public void exportMyTasksToCsv(OutputStream outputStream) {
        User currentUser = currentUserProvider.getCurrentUser();
        log.info("Starting safe user CSV stream export for user ID: {}", currentUser.getId());

        // Try-with-resources guarantees no hanging cursors or socket leaks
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
     * [Student Note - Low-Level JDBC Try-With-Resources]:
     * Demonstrates native JDBC streaming with automatic resource management.
     * Prevents HikariCP connection pool exhaustion by guaranteeing connection closure.
     */
    @Override
    public long countTasksViaSafeJdbcStream(Long projectId) {
        String sql = "SELECT COUNT(*) AS total_count FROM tasks WHERE project_id = ?";

        // Try-with-resources ensures Connection, PreparedStatement, and ResultSet
        // are closed even if an exception is thrown inside the try block.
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
            // [Student Note]: Translate low-level checked SQLException to domain-specific DatabaseStreamException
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
