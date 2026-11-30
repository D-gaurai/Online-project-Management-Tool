package com.projectmanager.backend.service;

import com.projectmanager.backend.dto.DashboardResponse;

/**
 * [Student Academic Note - Interface-Based Abstraction for Dashboard Analytics]:
 * This interface defines the contract for aggregating cross-domain metrics
 * (Projects, Tasks, Upcoming Deadlines, and Recent System Activity).
 *
 * Why an Interface is used:
 * 1. Decoupling aggregation logic from presentation controllers (`DashboardController`).
 * 2. Allows caching implementations (e.g. Redis caching for metrics) without modifying client code.
 */
public interface DashboardService {

    // Computes holistic dashboard metrics, task distributions, and activity feed
    DashboardResponse getDashboard();
}
