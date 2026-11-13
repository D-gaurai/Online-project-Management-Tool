package com.projectmanager.backend.service;

import java.io.OutputStream;

/**
 * Interface-based abstraction for streaming data export and report generation.
 * Enforces resource-safe stream handling via try-with-resources to eliminate
 * risk of memory leaks and connection starvation.
 */
public interface DataExportService {

    /**
     * Streams project tasks directly to the client output stream.
     * Guaranteed to close all streams and underlying database cursors via try-with-resources.
     *
     * @param projectId    Target project id
     * @param outputStream Output stream (e.g. HttpServletResponse.getOutputStream)
     */
    void exportProjectTasksToCsv(Long projectId, OutputStream outputStream);

    /**
     * Streams all tasks assigned to the current user directly to the client output stream.
     * Guaranteed to close all streams via try-with-resources.
     *
     * @param outputStream Output stream
     */
    void exportMyTasksToCsv(OutputStream outputStream);

    /**
     * Executes safe JDBC queries using try-with-resources (Connection, PreparedStatement, ResultSet)
     * to safely release database resources back to HikariCP pool.
     *
     * @param projectId Target project id
     * @return Total count of tasks verified via safe JDBC stream
     */
    long countTasksViaSafeJdbcStream(Long projectId);
}
