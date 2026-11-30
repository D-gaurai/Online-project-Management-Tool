package com.projectmanager.backend.service;

import com.projectmanager.backend.dto.ProjectRequest;
import com.projectmanager.backend.dto.ProjectResponse;
import com.projectmanager.backend.entity.Project;
import com.projectmanager.backend.entity.ProjectStatus;
import com.projectmanager.backend.entity.Role;
import com.projectmanager.backend.entity.User;
import com.projectmanager.backend.exception.DuplicateProjectMemberException;
import com.projectmanager.backend.exception.ProjectAccessDeniedException;
import com.projectmanager.backend.exception.ProjectNotFoundException;
import com.projectmanager.backend.repository.CommentRepository;
import com.projectmanager.backend.repository.ProjectMemberRepository;
import com.projectmanager.backend.repository.ProjectRepository;
import com.projectmanager.backend.repository.TaskRepository;
import com.projectmanager.backend.repository.UserRepository;
import com.projectmanager.backend.security.CurrentUserProvider;
import com.projectmanager.backend.service.impl.ProjectServiceImpl;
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
 * Unit tests for ProjectService interface implementation.
 * Verifies interface-based abstraction, domain exceptions, and role validation.
 */
@ExtendWith(MockitoExtension.class)
class ProjectServiceTest {

    @Mock
    private ProjectRepository projectRepository;

    @Mock
    private ProjectMemberRepository projectMemberRepository;

    @Mock
    private TaskRepository taskRepository;

    @Mock
    private CommentRepository commentRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private CurrentUserProvider currentUserProvider;

    @Mock
    private NotificationService notificationService;

    @InjectMocks
    private ProjectServiceImpl projectService;

    private User managerUser;
    private User memberUser;
    private Project sampleProject;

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
                .description("Sample description")
                .status(ProjectStatus.ACTIVE)
                .createdBy(managerUser)
                .build();
    }

    @Test
    @DisplayName("Should create project successfully when user is a Manager")
    void testCreateProject_Success() {
        when(currentUserProvider.getCurrentUser()).thenReturn(managerUser);
        when(projectRepository.save(any(Project.class))).thenAnswer(invocation -> {
            Project p = invocation.getArgument(0);
            p.setId(10L);
            return p;
        });

        ProjectRequest request = new ProjectRequest();
        request.setName("Alpha Project");
        request.setDescription("Sample description");
        request.setStartDate(LocalDate.now());

        ProjectResponse response = projectService.createProject(request);

        assertNotNull(response);
        assertEquals("Alpha Project", response.getName());
        verify(projectMemberRepository, times(1)).save(any());
        verify(projectRepository, times(1)).save(any(Project.class));
    }

    @Test
    @DisplayName("Should throw ProjectAccessDeniedException when regular Member attempts project creation")
    void testCreateProject_ForbiddenForMember() {
        when(currentUserProvider.getCurrentUser()).thenReturn(memberUser);

        ProjectRequest request = new ProjectRequest();
        request.setName("Illegal Project");

        assertThrows(ProjectAccessDeniedException.class, () -> projectService.createProject(request));
        verify(projectRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should retrieve project details when project exists")
    void testGetProjectById_Success() {
        when(projectRepository.findById(10L)).thenReturn(Optional.of(sampleProject));

        ProjectResponse response = projectService.getProjectById(10L);

        assertNotNull(response);
        assertEquals(10L, response.getId());
        assertEquals("Alpha Project", response.getName());
    }

    @Test
    @DisplayName("Should throw ProjectNotFoundException when project ID does not exist")
    void testGetProjectById_NotFound() {
        when(projectRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ProjectNotFoundException.class, () -> projectService.getProjectById(99L));
    }

    @Test
    @DisplayName("Should add new member and dispatch notification")
    void testAddMember_Success() {
        when(projectRepository.findById(10L)).thenReturn(Optional.of(sampleProject));
        when(currentUserProvider.getCurrentUser()).thenReturn(managerUser);
        when(userRepository.findById(2L)).thenReturn(Optional.of(memberUser));
        when(projectMemberRepository.existsByProjectIdAndUserId(10L, 2L)).thenReturn(false);

        projectService.addMember(10L, 2L);

        verify(projectMemberRepository, times(1)).save(any());
        verify(notificationService, times(1)).notifyUser(eq(memberUser), contains("Alpha Project"));
    }

    @Test
    @DisplayName("Should throw DuplicateProjectMemberException if user is already a project member")
    void testAddMember_Duplicate() {
        when(projectRepository.findById(10L)).thenReturn(Optional.of(sampleProject));
        when(currentUserProvider.getCurrentUser()).thenReturn(managerUser);
        when(userRepository.findById(2L)).thenReturn(Optional.of(memberUser));
        when(projectMemberRepository.existsByProjectIdAndUserId(10L, 2L)).thenReturn(true);

        assertThrows(DuplicateProjectMemberException.class, () -> projectService.addMember(10L, 2L));
        verify(projectMemberRepository, never()).save(any());
    }
}
