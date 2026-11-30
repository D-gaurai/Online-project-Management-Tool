package com.projectmanager.backend.service;

import java.io.OutputStream;

/**
 * Service interface for streaming data exports and database diagnostics.
 * Hides low-level I/O and streaming implementation details from controllers.
 */
public interface DataExportService {

    /**
     * Streams project tasks directly as CSV to the HTTP response output stream.
     * Guarantees stream and database cursor closure via try-with-resources.
     *
     * @param projectId    Target project id
     * @param outputStream Output stream to stream CSV bytes to
     */
    void exportProjectTasksToCsv(Long projectId, OutputStream outputStream);

    /**
     * Streams tasks assigned to the currently authenticated user as CSV.
     *
     * @param outputStream Output stream
     */
    void exportMyTasksToCsv(OutputStream outputStream);

    /**
     * Safe JDBC stream query demonstrating connection/statement closure.
     *
     * @param projectId Target project id
     * @return Total count of tasks verified via safe JDBC stream
     */
    long countTasksViaSafeJdbcStream(Long projectId);
}
