package com.azzaghanmi.dataimporthub.service;

import com.azzaghanmi.dataimporthub.domain.ImportContext;
import com.azzaghanmi.dataimporthub.domain.ImportResult;
import com.azzaghanmi.dataimporthub.domain.ImportSource;
import com.azzaghanmi.dataimporthub.domain.ParseOutcome;
import com.azzaghanmi.dataimporthub.domain.ParseOutcome.ParsedRow;
import com.azzaghanmi.dataimporthub.model.DataRow;
import com.azzaghanmi.dataimporthub.model.ImportJob;
import com.azzaghanmi.dataimporthub.parser.FileParser;
import com.azzaghanmi.dataimporthub.parser.ParserRegistry;
import com.azzaghanmi.dataimporthub.repository.DataRowRepository;
import com.azzaghanmi.dataimporthub.repository.ImportJobRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Processes ONE import job, from start to end:
 * <pre>
 * PENDING ──► RUNNING ──► parse file ──► save valid rows ──► SUCCESS / PARTIAL / FAILED
 * </pre>
 * Called on a virtual thread by {@link ImportJobServiceImpl}.
 */
@Component
public class ImportProcessor {

    private static final Logger LOG = LoggerFactory.getLogger(ImportProcessor.class);

    private final ImportJobRepository jobRepository;
    private final DataRowRepository dataRowRepository;
    private final ParserRegistry parserRegistry;

    public ImportProcessor(ImportJobRepository jobRepository,
                           DataRowRepository dataRowRepository,
                           ParserRegistry parserRegistry) {
        this.jobRepository = jobRepository;
        this.dataRowRepository = dataRowRepository;
        this.parserRegistry = parserRegistry;
    }

    public void process(Long jobId, ImportSource source) {
        // Java 25 – Scoped Value: the job id is visible to all code called inside run()
        ScopedValue.where(ImportContext.CURRENT_JOB_ID, jobId)
                .run(() -> doProcess(jobId, source));
    }

    private void doProcess(Long jobId, ImportSource source) {
        Optional<ImportJob> found = jobRepository.findById(jobId);
        if (found.isEmpty()) {
            LOG.warn("{} job not found, nothing to do", ImportContext.label());
            return;
        }

        ImportJob job = found.get();
        job.markRunning();
        job = jobRepository.save(job);
        LOG.info("{} started on {}", ImportContext.label(), Thread.currentThread());

        try {
            FileParser parser = parserRegistry.parserFor(source);
            List<ParseOutcome> outcomes = parser.parse(source);

            List<DataRow> rows = new ArrayList<>();
            for (ParseOutcome outcome : outcomes) {
                if (outcome instanceof ParsedRow(int rowNumber, String json)) {
                    rows.add(new DataRow(job, rowNumber, json));
                }
            }
            if (!rows.isEmpty()) {
                dataRowRepository.saveAll(rows);
            }

            job.complete(ImportResult.from(outcomes));
        } catch (RuntimeException e) {
            LOG.error("{} failed", ImportContext.label(), e);
            job.fail("Unexpected error: " + e.getMessage());
        }

        jobRepository.save(job);
        LOG.info("{} finished with status {}", ImportContext.label(), job.getStatus());
    }
}
