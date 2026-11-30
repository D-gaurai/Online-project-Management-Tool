package com.projectmanager.backend.service;

import com.projectmanager.backend.dto.TaskRequest;
import com.projectmanager.backend.dto.TaskResponse;
import com.projectmanager.backend.entity.*;
import com.projectmanager.backend.exception.InvalidTaskStatusException;
import com.projectmanager.backend.exception.ProjectNotFoundException;
import com.projectmanager.backend.exception.TaskAccessDeniedException;
import com.projectmanager.backend.exception.TaskNotFoundException;
import com.projectmanager.backend.repository.ProjectRepository;
import com.projectmanager.backend.repository.TaskRepository;
import com.projectmanager.backend.repository.UserRepository;
import com.projectmanager.backend.security.CurrentUserProvider;
import com.projectmanager.backend.service.impl.TaskServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit tests for TaskService interface implementation.
 * Validates task creation, permission checks, status changes, and domain exceptions.
 */
@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

    @Mock
    private TaskRepository taskRepository;

    @Mock
    private ProjectRepository projectRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private CurrentUserProvider currentUserProvider;

    @Mock
    private NotificationService notificationService;

    @InjectMocks
    private TaskServiceImpl taskService;

    private User managerUser;
    private User memberUser;
    private Project sampleProject;
    private Task sampleTask;

    @BeforeEach
    void setUp() {
        managerUser = User.builder()
                .id(1L)
                .name("Manager Alice")
                .email("alice@test.com")
                .role(Role.MANAGER)
                .build();

        memberUser = User.builder()
                .id(2L)
                .name("Member Bob")
                .email("bob@test.com")
                .role(Role.MEMBER)
                .build();

        sampleProject = Project.builder()
                .id(10L)
                .name("Alpha Project")
                .status(ProjectStatus.ACTIVE)
                .createdBy(managerUser)
                .build();

        sampleTask = Task.builder()
                .id(100L)
                .title("Implement Authentication")
                .description("Build JWT auth filter")
                .status(TaskStatus.TODO)
                .priority(TaskPriority.HIGH)
                .project(sampleProject)
                .assignedTo(memberUser)
                .createdBy(managerUser)
                .build();
    }

    @Test
    @DisplayName("Should create task successfully when requested by Manager")
    void testCreateTask_Success() {
        when(currentUserProvider.getCurrentUser()).thenReturn(managerUser);
        when(projectRepository.findById(10L)).thenReturn(Optional.of(sampleProject));
        when(userRepository.findById(2L)).thenReturn(Optional.of(memberUser));
        when(taskRepository.save(any(Task.class))).thenAnswer(invocation -> {
            Task t = invocation.getArgument(0);
            t.setId(100L);
            return t;
        });

        TaskRequest request = new TaskRequest();
        request.setTitle("Implement Authentication");
        request.setDescription("Build JWT auth filter");
        request.setPriority("HIGH");
        request.setProjectId(10L);
        request.setAssignedToId(2L);
        request.setDeadline(LocalDate.now().plusDays(5));

        TaskResponse response = taskService.createTask(request);

        assertNotNull(response);
        assertEquals("Implement Authentication", response.getTitle());
        assertEquals("HIGH", response.getPriority());
        verify(taskRepository, times(1)).save(any(Task.class));
        verify(notificationService, times(1)).notifyUser(eq(memberUser), contains("New task assigned"));
    }

    @Test
    @DisplayName("Should throw TaskAccessDeniedException when regular Member attempts to create a task")
    void testCreateTask_ForbiddenForMember() {
        when(currentUserProvider.getCurrentUser()).thenReturn(memberUser);

        TaskRequest request = new TaskRequest();
        request.setTitle("Illegal Task");

        assertThrows(TaskAccessDeniedException.class, () -> taskService.createTask(request));
        verify(taskRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should throw ProjectNotFoundException when task assigned to non-existent project")
    void testCreateTask_ProjectNotFound() {
        when(currentUserProvider.getCurrentUser()).thenReturn(managerUser);
        when(projectRepository.findById(99L)).thenReturn(Optional.empty());

        TaskRequest request = new TaskRequest();
        request.setProjectId(99L);
        request.setTitle("Test Task");

        assertThrows(ProjectNotFoundException.class, () -> taskService.createTask(request));
    }

    @Test
    @DisplayName("Should allow assigned user to update task status")
    void testUpdateTaskStatus_SuccessByAssignee() {
        when(taskRepository.findById(100L)).thenReturn(Optional.of(sampleTask));
        when(currentUserProvider.getCurrentUser()).thenReturn(memberUser);
        when(taskRepository.save(any(Task.class))).thenReturn(sampleTask);

        TaskResponse response = taskService.updateTaskStatus(100L, "IN_PROGRESS");

        assertNotNull(response);
        assertEquals(TaskStatus.IN_PROGRESS, sampleTask.getStatus());
        verify(taskRepository, times(1)).save(sampleTask);
    }

    @Test
    @DisplayName("Should throw TaskAccessDeniedException when unassigned member tries to update task status")
    void testUpdateTaskStatus_ForbiddenForOtherMember() {
        User otherMember = User.builder().id(9L).name("Other").role(Role.MEMBER).build();

        when(taskRepository.findById(100L)).thenReturn(Optional.of(sampleTask));
        when(currentUserProvider.getCurrentUser()).thenReturn(otherMember);

        assertThrows(TaskAccessDeniedException.class, () -> taskService.updateTaskStatus(100L, "COMPLETED"));
        verify(taskRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should throw InvalidTaskStatusException when status string is invalid")
    void testUpdateTaskStatus_InvalidStatus() {
        when(taskRepository.findById(100L)).thenReturn(Optional.of(sampleTask));
        when(currentUserProvider.getCurrentUser()).thenReturn(memberUser);

        assertThrows(InvalidTaskStatusException.class, () -> taskService.updateTaskStatus(100L, "INVALID_STATE"));
    }

    @Test
    @DisplayName("Should throw TaskNotFoundException when task does not exist")
    void testGetTaskById_NotFound() {
        when(taskRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(TaskNotFoundException.class, () -> taskService.getTaskById(999L));
    }
}
