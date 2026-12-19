package com.azzaghanmi.dataimporthub.web.api;

import com.azzaghanmi.dataimporthub.dto.DatasetSummary;
import com.azzaghanmi.dataimporthub.dto.JobSummary;
import com.azzaghanmi.dataimporthub.service.DatasetService;
import com.azzaghanmi.dataimporthub.service.ImportJobService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Read-only REST API (JSON), e.g. for monitoring tools or other services.
 */
@RestController
@RequestMapping("/api")
public class ImportApiController {

    private final DatasetService datasetService;
    private final ImportJobService jobService;

    public ImportApiController(DatasetService datasetService, ImportJobService jobService) {
        this.datasetService = datasetService;
        this.jobService = jobService;
    }

    @GetMapping("/datasets")
    public List<DatasetSummary> datasets() {
        return datasetService.findAll().stream().map(DatasetSummary::from).toList();
    }

    @GetMapping("/datasets/{id}")
    public DatasetSummary dataset(@PathVariable Long id) {
        return DatasetSummary.from(datasetService.findById(id));
    }

    @GetMapping("/jobs")
    public List<JobSummary> jobs() {
        return jobService.findAll().stream().map(JobSummary::from).toList();
    }

    @GetMapping("/jobs/{id}")
    public JobSummary job(@PathVariable Long id) {
        return JobSummary.from(jobService.findById(id));
    }
}
