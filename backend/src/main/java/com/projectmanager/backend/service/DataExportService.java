package com.projectmanager.backend.service;

import java.io.OutputStream;

/**
 * [Student Academic Note - Interface-Based Abstraction & Stream Management]:
 * Contract for streaming data exports and database diagnostics.
 *
 * Why this is structured as an interface:
 * 1. Interface-based abstraction hides the low-level IO/JDBC details from Controllers.
 * 2. It defines clean streaming contracts that require implementations to handle
 *    all streams and database connections safely via try-with-resources.
 * 3. Prevents memory leaks by streaming data directly to client instead of buffering
 *    huge lists in JVM heap memory.
 */
public interface DataExportService {

    /**
     * Streams project tasks directly as CSV to the HTTP response output stream.
     * Must be implemented using try-with-resources to guarantee stream and DB cursor closure.
     *
     * @param projectId    Target project id
     * @param outputStream Output stream to stream CSV bytes to
     */
    void exportProjectTasksToCsv(Long projectId, OutputStream outputStream);

    /**
     * Streams tasks assigned to the currently authenticated user as CSV.
     * Uses try-with-resources to guarantee zero memory or cursor leaks.
     *
     * @param outputStream Output stream
     */
    void exportMyTasksToCsv(OutputStream outputStream);

    /**
     * Direct JDBC streaming query demonstration using try-with-resources.
     * Ensures Connection, PreparedStatement, and ResultSet are always returned to HikariCP pool.
     *
     * @param projectId Target project id
     * @return Total count of tasks verified via safe JDBC stream
     */
    long countTasksViaSafeJdbcStream(Long projectId);
}
