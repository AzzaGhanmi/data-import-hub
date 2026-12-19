package com.azzaghanmi.dataimporthub.dto;

import com.azzaghanmi.dataimporthub.model.Dataset;

import java.time.LocalDateTime;

/**
 * JSON view of a dataset returned by the REST API.
 */
public record DatasetSummary(Long id, String name, String description, int jobCount, LocalDateTime createdAt) {

    public static DatasetSummary from(Dataset dataset) {
        return new DatasetSummary(
                dataset.getId(),
                dataset.getName(),
                dataset.getDescription(),
                dataset.getJobs().size(),
                dataset.getCreatedAt());
    }
}
