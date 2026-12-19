package com.azzaghanmi.dataimporthub.dto;

/**
 * Figures shown on the home page.
 */
public record DashboardStats(
        long datasets,
        long jobs,
        long successfulJobs,
        long partialJobs,
        long failedJobs,
        long importedRows) {
}
