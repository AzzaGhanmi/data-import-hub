package com.azzaghanmi.dataimporthub.service;

import com.azzaghanmi.dataimporthub.config.ImportExecutorConfig;
import com.azzaghanmi.dataimporthub.domain.ImportSource;
import com.azzaghanmi.dataimporthub.domain.JobStatus;
import com.azzaghanmi.dataimporthub.dto.DashboardStats;
import com.azzaghanmi.dataimporthub.exception.ResourceNotFoundException;
import com.azzaghanmi.dataimporthub.model.DataRow;
import com.azzaghanmi.dataimporthub.model.Dataset;
import com.azzaghanmi.dataimporthub.model.ImportJob;
import com.azzaghanmi.dataimporthub.repository.DataRowRepository;
import com.azzaghanmi.dataimporthub.repository.DatasetRepository;
import com.azzaghanmi.dataimporthub.repository.ImportJobRepository;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.concurrent.ExecutorService;

/**
 * SOLID – <b>SRP</b>: this service creates and queries jobs.
 * The actual processing of a file is delegated to {@link ImportProcessor}.
 */
@Service
public class ImportJobServiceImpl implements ImportJobService {

    private final DatasetRepository datasetRepository;
    private final ImportJobRepository jobRepository;
    private final DataRowRepository dataRowRepository;
    private final ImportProcessor importProcessor;
    private final ExecutorService importExecutor;

    public ImportJobServiceImpl(DatasetRepository datasetRepository,
                                ImportJobRepository jobRepository,
                                DataRowRepository dataRowRepository,
                                ImportProcessor importProcessor,
                                // @Qualifier chooses WHICH executor bean to inject (DIP, as seen in class)
                                @Qualifier(ImportExecutorConfig.IMPORT_EXECUTOR) ExecutorService importExecutor) {
        this.datasetRepository = datasetRepository;
        this.jobRepository = jobRepository;
        this.dataRowRepository = dataRowRepository;
        this.importProcessor = importProcessor;
        this.importExecutor = importExecutor;
    }

    /**
     * Not @Transactional on purpose: the job must be saved (committed) BEFORE
     * the virtual thread starts reading it.
     */
    @Override
    public ImportJob startImport(Long datasetId, String fileName, String content) {
        Dataset dataset = datasetRepository.findById(datasetId)
                .orElseThrow(() -> new ResourceNotFoundException("Dataset", datasetId));

        // Throws UnsupportedFileException for a wrong extension: no job is created
        ImportSource source = ImportSource.of(fileName, content);

        ImportJob job = jobRepository.save(new ImportJob(dataset, source.fileName(), source.format()));
        Long jobId = job.getId();

        // Java 21 – the import runs on a new virtual thread
        importExecutor.execute(() -> importProcessor.process(jobId, source));
        return job;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ImportJob> findAll() {
        return jobRepository.findAllByOrderByCreatedAtDesc();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ImportJob> findRecent() {
        return jobRepository.findTop5ByOrderByCreatedAtDesc();
    }

    @Override
    @Transactional(readOnly = true)
    public ImportJob findById(Long id) {
        return jobRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Import job", id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<DataRow> previewRows(Long jobId) {
        return dataRowRepository.findTop50ByJobIdOrderByRowNumberAsc(jobId);
    }

    @Override
    @Transactional(readOnly = true)
    public DashboardStats stats() {
        return new DashboardStats(
                datasetRepository.count(),
                jobRepository.count(),
                jobRepository.countByStatus(JobStatus.SUCCESS),
                jobRepository.countByStatus(JobStatus.PARTIAL),
                jobRepository.countByStatus(JobStatus.FAILED),
                dataRowRepository.count());
    }
}
