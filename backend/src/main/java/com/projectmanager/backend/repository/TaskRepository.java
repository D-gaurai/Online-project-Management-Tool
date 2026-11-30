package com.projectmanager.backend.repository;

import com.projectmanager.backend.entity.Task;
import com.projectmanager.backend.entity.TaskStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Stream;

/**
 * [Student Academic Note - Data Access Layer & Streaming]:
 * Spring Data JPA repository for the Task entity.
 *
 * Why we use Streaming Queries here:
 * 1. Traditional `List<Task>` fetches all records into JVM heap at once, which can cause
 *    OutOfMemoryError on large datasets.
 * 2. Returning `Stream<Task>` allows streaming data row-by-row directly from the database cursor.
 * 3. [Critical Viva Point]: A database Stream holds an open JDBC Connection and ResultSet.
 *    Therefore, any caller MUST wrap this stream in a `try-with-resources` block so that
 *    the Stream's `close()` method is automatically called, preventing HikariCP connection leaks!
 */
public interface TaskRepository extends JpaRepository<Task, Long> {

    // Standard list queries derived by Spring Data method naming conventions
    List<Task> findByProjectId(Long projectId);

    List<Task> findByAssignedToId(Long userId);

    List<Task> findByTitleContainingIgnoreCase(String title);

    List<Task> findByDeadlineBetween(LocalDate start, LocalDate end);

    long countByStatus(TaskStatus status);

    /**
     * [Student Note - Database Stream Query]:
     * Returns a Java 8 Stream connected to the database cursor.
     * Joined with FETCH to eliminate the N+1 SELECT query problem.
     * MUST be used inside try-with-resources: try (Stream<Task> stream = repo.streamAllByProjectId(...))
     */
    @Query("SELECT t FROM Task t LEFT JOIN FETCH t.assignedTo WHERE t.project.id = :projectId ORDER BY t.createdAt ASC")
    Stream<Task> streamAllByProjectId(@Param("projectId") Long projectId);

    /**
     * [Student Note - Database Stream Query for User Tasks]:
     * Streams tasks for a user with joined project data.
     * Consumed with try-with-resources to ensure the JDBC cursor is released immediately.
     */
    @Query("SELECT t FROM Task t LEFT JOIN FETCH t.project WHERE t.assignedTo.id = :userId ORDER BY t.deadline ASC")
    Stream<Task> streamAllByAssignedToId(@Param("userId") Long userId);
}
