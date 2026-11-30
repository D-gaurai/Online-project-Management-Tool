package com.projectmanager.backend.service.impl;

import com.projectmanager.backend.dto.ProjectRequest;
import com.projectmanager.backend.dto.ProjectResponse;
import com.projectmanager.backend.dto.UserResponse;
import com.projectmanager.backend.entity.*;
import com.projectmanager.backend.exception.*;
import com.projectmanager.backend.repository.*;
import com.projectmanager.backend.security.CurrentUserProvider;
import com.projectmanager.backend.service.NotificationService;
import com.projectmanager.backend.service.ProjectService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * [Student Academic Note - Service Implementation & Domain Logic]:
 * Concrete implementation of ProjectService interface.
 *
 * Key Design Highlights:
 * 1. Interface-Based Abstraction: Implements ProjectService so callers depend strictly on the abstraction.
 * 2. Domain-Specific Exceptions: Throws ProjectNotFoundException, ProjectAccessDeniedException,
 *    and DuplicateProjectMemberException instead of generic Exception or generic BadRequest.
 * 3. Spring Transaction Management: Uses @Transactional to ensure atomic database changes
 *    (e.g., project deletion cleans up comments, tasks, and memberships together).
 */
@Service
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final ProjectMemberRepository projectMemberRepository;
    private final TaskRepository taskRepository;
    private final CommentRepository commentRepository;
    private final UserRepository userRepository;
    private final CurrentUserProvider currentUserProvider;
    private final NotificationService notificationService;

    // Constructor injection: Recommended by Spring team for immutability and testability
    public ProjectServiceImpl(ProjectRepository projectRepository,
                              ProjectMemberRepository projectMemberRepository,
                              TaskRepository taskRepository,
                              CommentRepository commentRepository,
                              UserRepository userRepository,
                              CurrentUserProvider currentUserProvider,
                              NotificationService notificationService) {
        this.projectRepository = projectRepository;
        this.projectMemberRepository = projectMemberRepository;
        this.taskRepository = taskRepository;
        this.commentRepository = commentRepository;
        this.userRepository = userRepository;
        this.currentUserProvider = currentUserProvider;
        this.notificationService = notificationService;
    }

    @Override
    @Transactional
    public ProjectResponse createProject(ProjectRequest request) {
        User currentUser = currentUserProvider.getCurrentUser();

        // [Student Note]: Role-based check - Members cannot create projects
        if (currentUser.getRole() == Role.MEMBER) {
            throw new ProjectAccessDeniedException("Members are not allowed to create projects");
        }

        Project project = Project.builder()
                .name(request.getName().trim())
                .description(request.getDescription())
                .status(ProjectStatus.ACTIVE)
                .startDate(request.getStartDate())
                .endDate(request.getEndDate())
                .createdBy(currentUser)
                .build();

        projectRepository.save(project);

        // Creator automatically becomes a project member
        ProjectMember member = ProjectMember.builder()
                .project(project)
                .user(currentUser)
                .build();
        projectMemberRepository.save(member);

        return toResponse(project);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponse> getAllProjects() {
        return projectRepository.findAll().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponse> getMyProjects() {
        User currentUser = currentUserProvider.getCurrentUser();

        // Fetch projects where user is explicitly a member
        List<Project> memberOf = projectMemberRepository.findByUserId(currentUser.getId())
                .stream()
                .map(ProjectMember::getProject)
                .collect(Collectors.toList());

        // Fetch projects created by this user
        List<Project> created = projectRepository.findByCreatedById(currentUser.getId());

        // Merge both lists removing duplicates while preserving insertion order
        Map<Long, Project> merged = new LinkedHashMap<>();
        for (Project p : created) {
            merged.put(p.getId(), p);
        }
        for (Project p : memberOf) {
            merged.put(p.getId(), p);
        }

        return merged.values().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponse> searchProjects(String keyword) {
        return projectRepository.findByNameContainingIgnoreCase(keyword.trim()).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public ProjectResponse getProjectById(Long id) {
        return toResponse(findProjectOrThrow(id));
    }

    @Override
    @Transactional
    public ProjectResponse updateProject(Long id, ProjectRequest request) {
        Project project = findProjectOrThrow(id);
        checkManagerOrAdmin();

        project.setName(request.getName().trim());
        project.setDescription(request.getDescription());
        project.setStartDate(request.getStartDate());
        project.setEndDate(request.getEndDate());

        projectRepository.save(project);
        return toResponse(project);
    }

    @Override
    @Transactional
    public void updateProjectStatus(Long id, String status) {
        Project project = findProjectOrThrow(id);
        checkManagerOrAdmin();

        try {
            project.setStatus(ProjectStatus.valueOf(status.toUpperCase()));
        } catch (IllegalArgumentException | NullPointerException e) {
            // [Student Note]: Use domain-specific validation exception instead of generic error
            throw new InvalidProjectStatusException(status);
        }
        projectRepository.save(project);
    }

    @Override
    @Transactional
    public void deleteProject(Long id) {
        Project project = findProjectOrThrow(id);
        checkManagerOrAdmin();

        // Foreign key cleanup before deleting project entity:
        // 1. Delete comments on all project tasks
        // 2. Delete tasks belonging to this project
        // 3. Delete project memberships
        // 4. Finally delete the project itself
        List<Task> tasks = taskRepository.findByProjectId(id);
        for (Task task : tasks) {
            commentRepository.deleteByTaskId(task.getId());
        }
        taskRepository.deleteAll(tasks);

        projectMemberRepository.deleteByProjectId(id);
        projectRepository.delete(project);
    }

    @Override
    @Transactional
    public void addMember(Long projectId, Long userId) {
        Project project = findProjectOrThrow(projectId);
        checkManagerOrAdmin();

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException(userId));

        // [Student Note]: Prevent duplicate membership with custom domain exception
        if (projectMemberRepository.existsByProjectIdAndUserId(projectId, userId)) {
            throw new DuplicateProjectMemberException("User '" + user.getName() + "' is already a member of this project");
        }

        ProjectMember member = ProjectMember.builder()
                .project(project)
                .user(user)
                .build();
        projectMemberRepository.save(member);

        // Send in-app notification to the newly added member
        notificationService.notifyUser(user, "You were added to project: " + project.getName());
    }

    @Override
    @Transactional
    public void removeMember(Long projectId, Long userId) {
        findProjectOrThrow(projectId);
        checkManagerOrAdmin();
        projectMemberRepository.deleteByProjectIdAndUserId(projectId, userId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserResponse> getProjectMembers(Long projectId) {
        findProjectOrThrow(projectId);
        return projectMemberRepository.findByProjectId(projectId).stream()
                .map(pm -> UserResponse.builder()
                        .id(pm.getUser().getId())
                        .name(pm.getUser().getName())
                        .email(pm.getUser().getEmail())
                        .role(pm.getUser().getRole().name())
                        .active(pm.getUser().isActive())
                        .build())
                .collect(Collectors.toList());
    }

    // Helper: Validates that the current user has manager or admin rights
    private void checkManagerOrAdmin() {
        User currentUser = currentUserProvider.getCurrentUser();
        if (currentUser.getRole() == Role.MEMBER) {
            throw new ProjectAccessDeniedException("Only managers and admins can perform this action");
        }
    }

    // Helper: Fetches project or throws domain-specific 404 exception
    private Project findProjectOrThrow(Long id) {
        return projectRepository.findById(id)
                .orElseThrow(() -> new ProjectNotFoundException(id));
    }

    // Helper: Maps Project entity to clean ProjectResponse DTO with computed task stats
    private ProjectResponse toResponse(Project project) {
        List<Task> tasks = taskRepository.findByProjectId(project.getId());
        long completed = tasks.stream().filter(t -> t.getStatus() == TaskStatus.COMPLETED).count();

        return ProjectResponse.builder()
                .id(project.getId())
                .name(project.getName())
                .description(project.getDescription())
                .status(project.getStatus().name())
                .startDate(project.getStartDate())
                .endDate(project.getEndDate())
                .createdByName(project.getCreatedBy() != null ? project.getCreatedBy().getName() : "System")
                .createdAt(project.getCreatedAt())
                .totalTasks(tasks.size())
                .completedTasks((int) completed)
                .build();
    }
}
