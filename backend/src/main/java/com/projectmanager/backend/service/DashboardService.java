package com.projectmanager.backend.service;

import com.projectmanager.backend.dto.DashboardResponse;

/**
 * Interface contract for dashboard metrics and activity feed.
 * Demonstrates interface-based abstraction.
 */
public interface DashboardService {

    DashboardResponse getDashboard();
}
