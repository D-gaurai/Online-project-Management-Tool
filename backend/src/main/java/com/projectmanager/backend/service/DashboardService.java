package com.projectmanager.backend.service;

import com.projectmanager.backend.dto.DashboardResponse;

/**
 * Service interface for dashboard metrics and activity feed.
 * Aggregates statistics across projects, tasks, and team activities.
 */
public interface DashboardService {

    // Computes dashboard metrics, task distributions, and activity feed
    DashboardResponse getDashboard();
}
