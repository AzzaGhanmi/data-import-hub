package com.azzaghanmi.dataimporthub.service;

import com.azzaghanmi.dataimporthub.dto.DashboardStats;
import com.azzaghanmi.dataimporthub.model.DataRow;
import com.azzaghanmi.dataimporthub.model.ImportJob;

import java.util.List;

/**
 * Use cases about import jobs.
 */
public interface ImportJobService {

    /**
     * Creates a PENDING job and starts processing it in the background.
     *
     * @return the created job (its status changes later)
     */
    ImportJob startImport(Long datasetId, String fileName, String content);

    List<ImportJob> findAll();

    List<ImportJob> findRecent();

    ImportJob findById(Long id);

    /** @return the first 50 imported rows of a job */
    List<DataRow> previewRows(Long jobId);

    DashboardStats stats();
}
