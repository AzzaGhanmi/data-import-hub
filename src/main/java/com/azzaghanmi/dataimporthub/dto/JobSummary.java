package com.azzaghanmi.dataimporthub.dto;

import com.azzaghanmi.dataimporthub.domain.FileFormat;
import com.azzaghanmi.dataimporthub.domain.JobStatus;
import com.azzaghanmi.dataimporthub.model.ImportJob;

import java.time.LocalDateTime;

/**
 * JSON view of an import job returned by the REST API.
 */
public record JobSummary(
        Long id,
        Long datasetId,
        String datasetName,
        String fileName,
        FileFormat format,
        JobStatus status,
        int totalRows,
        int validRows,
        int rejectedRows,
        String errorMessage,
        LocalDateTime createdAt,
        LocalDateTime finishedAt) {

    public static JobSummary from(ImportJob job) {
        return new JobSummary(
                job.getId(),
                job.getDataset().getId(),
                job.getDataset().getName(),
                job.getFileName(),
                job.getFormat(),
                job.getStatus(),
                job.getTotalRows(),
                job.getValidRows(),
                job.getRejectedRows(),
                job.getErrorMessage(),
                job.getCreatedAt(),
                job.getFinishedAt());
    }
}
