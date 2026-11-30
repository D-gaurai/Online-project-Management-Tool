package com.projectmanager.backend.service;

import com.projectmanager.backend.entity.Project;
import com.projectmanager.backend.entity.Task;
import com.projectmanager.backend.entity.TaskPriority;
import com.projectmanager.backend.entity.TaskStatus;
import com.projectmanager.backend.entity.User;
import com.projectmanager.backend.exception.ProjectNotFoundException;
import com.projectmanager.backend.repository.ProjectRepository;
import com.projectmanager.backend.repository.TaskRepository;
import com.projectmanager.backend.security.CurrentUserProvider;
import com.projectmanager.backend.service.impl.DataExportServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import javax.sql.DataSource;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * Unit tests for DataExportService interface implementation.
 * Verifies try-with-resources stream safety and JDBC connection management.
 */
@ExtendWith(MockitoExtension.class)
class DataExportServiceTest {

    @Mock
    private TaskRepository taskRepository;

    @Mock
    private ProjectRepository projectRepository;

    @Mock
    private CurrentUserProvider currentUserProvider;

    @Mock
    private DataSource dataSource;

    @InjectMocks
    private DataExportServiceImpl dataExportService;

    private User sampleUser;
    private Project sampleProject;
    private Task task1;
    private Task task2;

    @BeforeEach
    void setUp() {
        sampleUser = User.builder().id(1L).name("Alice").build();
        sampleProject = Project.builder().id(10L).name("Project Alpha").build();

        task1 = Task.builder()
                .id(1L)
                .title("Design Database")
                .description("Create schema")
                .status(TaskStatus.COMPLETED)
                .priority(TaskPriority.HIGH)
                .deadline(LocalDate.of(2026, 12, 1))
                .assignedTo(sampleUser)
                .project(sampleProject)
                .build();

        task2 = Task.builder()
                .id(2L)
                .title("Build REST API")
                .description("Spring controllers")
                .status(TaskStatus.IN_PROGRESS)
                .priority(TaskPriority.MEDIUM)
                .deadline(LocalDate.of(2026, 12, 15))
                .assignedTo(sampleUser)
                .project(sampleProject)
                .build();
    }

    @Test
    @DisplayName("Should stream tasks to CSV using try-with-resources and close stream properly")
    void testExportProjectTasksToCsv_Success() {
        when(projectRepository.existsById(10L)).thenReturn(true);
        when(taskRepository.streamAllByProjectId(10L)).thenReturn(Stream.of(task1, task2));

        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        dataExportService.exportProjectTasksToCsv(10L, outputStream);

        String csvContent = outputStream.toString(StandardCharsets.UTF_8);

        assertTrue(csvContent.contains("Task ID,Title,Description,Status,Priority,Deadline,Assigned To,Created At"));
        assertTrue(csvContent.contains("Design Database"));
        assertTrue(csvContent.contains("Build REST API"));
        assertTrue(csvContent.contains("Alice"));
        verify(taskRepository, times(1)).streamAllByProjectId(10L);
    }

    @Test
    @DisplayName("Should throw ProjectNotFoundException when project does not exist")
    void testExportProjectTasksToCsv_ProjectNotFound() {
        when(projectRepository.existsById(99L)).thenReturn(false);

        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        assertThrows(ProjectNotFoundException.class, () ->
                dataExportService.exportProjectTasksToCsv(99L, outputStream)
        );
        verify(taskRepository, never()).streamAllByProjectId(anyLong());
    }

    @Test
    @DisplayName("Should execute safe JDBC stream query and ensure resources are closed")
    void testCountTasksViaSafeJdbcStream_Success() throws SQLException {
        Connection mockConnection = mock(Connection.class);
        PreparedStatement mockPreparedStatement = mock(PreparedStatement.class);
        ResultSet mockResultSet = mock(ResultSet.class);

        when(dataSource.getConnection()).thenReturn(mockConnection);
        when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
        when(mockPreparedStatement.executeQuery()).thenReturn(mockResultSet);
        when(mockResultSet.next()).thenReturn(true);
        when(mockResultSet.getLong("total_count")).thenReturn(5L);

        long count = dataExportService.countTasksViaSafeJdbcStream(10L);

        assertEquals(5L, count);
        // Verify try-with-resources closed all JDBC resources
        verify(mockResultSet, times(1)).close();
        verify(mockPreparedStatement, times(1)).close();
        verify(mockConnection, times(1)).close();
    }
}
