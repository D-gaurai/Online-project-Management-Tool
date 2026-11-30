package com.projectmanager.backend.service.impl;

import com.projectmanager.backend.dto.CommentRequest;
import com.projectmanager.backend.dto.CommentResponse;
import com.projectmanager.backend.entity.Comment;
import com.projectmanager.backend.entity.Task;
import com.projectmanager.backend.entity.User;
import com.projectmanager.backend.exception.TaskNotFoundException;
import com.projectmanager.backend.repository.CommentRepository;
import com.projectmanager.backend.repository.TaskRepository;
import com.projectmanager.backend.security.CurrentUserProvider;
import com.projectmanager.backend.service.CommentService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * [Student Academic Note - Concrete Comment Service]:
 * Concrete implementation of `CommentService`.
 *
 * OOP and Architecture Concepts:
 * 1. Interface-based abstraction: Injected into controllers as `CommentService`.
 * 2. Domain-specific exception: Throws `TaskNotFoundException` when attempting to comment on a non-existent task.
 * 3. Read/Write Transaction Management: Read-only queries use `@Transactional(readOnly = true)` to avoid unnecessary dirty checks.
 */
@Service
public class CommentServiceImpl implements CommentService {

    private final CommentRepository commentRepository;
    private final TaskRepository taskRepository;
    private final CurrentUserProvider currentUserProvider;

    public CommentServiceImpl(CommentRepository commentRepository,
                              TaskRepository taskRepository,
                              CurrentUserProvider currentUserProvider) {
        this.commentRepository = commentRepository;
        this.taskRepository = taskRepository;
        this.currentUserProvider = currentUserProvider;
    }

    @Override
    @Transactional
    public CommentResponse addComment(Long taskId, CommentRequest request) {
        // [Student Note - Domain Exception]: Throws 404 domain exception if task does not exist
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new TaskNotFoundException(taskId));

        User currentUser = currentUserProvider.getCurrentUser();

        Comment comment = Comment.builder()
                .content(request.getContent().trim())
                .task(task)
                .author(currentUser)
                .build();

        commentRepository.save(comment);
        return toResponse(comment);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CommentResponse> getCommentsByTask(Long taskId) {
        // [Student Note - Performance]: Read-only query retrieves comments ordered chronologically
        return commentRepository.findByTaskIdOrderByCreatedAtAsc(taskId).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    // [Student Note - DTO Transformation]: Maps Comment entity to CommentResponse DTO
    private CommentResponse toResponse(Comment comment) {
        return CommentResponse.builder()
                .id(comment.getId())
                .content(comment.getContent())
                .authorName(comment.getAuthor().getName())
                .createdAt(comment.getCreatedAt())
                .build();
    }
}
