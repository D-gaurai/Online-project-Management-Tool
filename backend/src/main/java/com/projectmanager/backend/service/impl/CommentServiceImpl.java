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
 * Concrete implementation of the CommentService interface.
 * Handles comment creation and retrieval for project tasks.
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
        return commentRepository.findByTaskIdOrderByCreatedAtAsc(taskId).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    private CommentResponse toResponse(Comment comment) {
        return CommentResponse.builder()
                .id(comment.getId())
                .content(comment.getContent())
                .authorName(comment.getAuthor().getName())
                .createdAt(comment.getCreatedAt())
                .build();
    }
}
