package com.musanid.helpdesk.service;

import java.util.Map;

/** Numbers shown on the admin dashboard. */
public record DashboardStats(
        long totalTickets,
        Map<String, Long> byStatus,
        Map<String, Long> byCategory,
        long openCritical,
        double averageResolutionHours,
        Map<String, Long> openPerTechnician) {
}
