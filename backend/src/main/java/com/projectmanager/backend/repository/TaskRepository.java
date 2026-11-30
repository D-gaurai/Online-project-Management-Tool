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
 * Spring Data JPA repository for the Task entity.
 * Provides standard CRUD operations and cursor-based streaming queries.
 */
public interface TaskRepository extends JpaRepository<Task, Long> {

    List<Task> findByProjectId(Long projectId);

    List<Task> findByAssignedToId(Long userId);

    List<Task> findByTitleContainingIgnoreCase(String title);

    List<Task> findByDeadlineBetween(LocalDate start, LocalDate end);

    long countByStatus(TaskStatus status);

    /**
     * Streams tasks by project ID using an active database cursor.
     * JOIN FETCH prevents N+1 query overhead. Caller must consume inside try-with-resources.
     */
    @Query("SELECT t FROM Task t LEFT JOIN FETCH t.assignedTo WHERE t.project.id = :projectId ORDER BY t.createdAt ASC")
    Stream<Task> streamAllByProjectId(@Param("projectId") Long projectId);

    /**
     * Streams tasks assigned to a specific user.
     * Caller must consume inside try-with-resources to ensure JDBC cursor closure.
     */
    @Query("SELECT t FROM Task t LEFT JOIN FETCH t.project WHERE t.assignedTo.id = :userId ORDER BY t.createdAt ASC")
    Stream<Task> streamAllByAssignedToId(@Param("userId") Long userId);
}
