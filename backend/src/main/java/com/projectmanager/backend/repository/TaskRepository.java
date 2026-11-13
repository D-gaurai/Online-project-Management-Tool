package com.projectmanager.backend.repository;

import com.projectmanager.backend.entity.Task;
import com.projectmanager.backend.entity.TaskStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Stream;

public interface TaskRepository extends JpaRepository<Task, Long> {

    List<Task> findByProjectId(Long projectId);

    List<Task> findByAssignedToId(Long userId);

    List<Task> findByTitleContainingIgnoreCase(String title);

    List<Task> findByDeadlineBetween(LocalDate start, LocalDate end);

    long countByStatus(TaskStatus status);

    /**
     * Database streaming query: streams tasks for a project.
     * Note: Must be invoked within a transaction and consumed via try-with-resources
     * to safely close underlying database cursor and release connection to pool.
     */
    @Query("SELECT t FROM Task t LEFT JOIN FETCH t.assignedTo WHERE t.project.id = :projectId ORDER BY t.createdAt ASC")
    Stream<Task> streamAllByProjectId(@Param("projectId") Long projectId);

    /**
     * Database streaming query: streams tasks assigned to a specific user.
     * Note: Must be consumed via try-with-resources to prevent connection pool leaks.
     */
    @Query("SELECT t FROM Task t LEFT JOIN FETCH t.project WHERE t.assignedTo.id = :userId ORDER BY t.deadline ASC")
    Stream<Task> streamAllByAssignedToId(@Param("userId") Long userId);
}
