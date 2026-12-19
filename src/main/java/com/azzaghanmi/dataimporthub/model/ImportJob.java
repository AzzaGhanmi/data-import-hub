package com.azzaghanmi.dataimporthub.model;

import com.azzaghanmi.dataimporthub.domain.FileFormat;
import com.azzaghanmi.dataimporthub.domain.ImportResult;
import com.azzaghanmi.dataimporthub.domain.ImportResult.Failure;
import com.azzaghanmi.dataimporthub.domain.ImportResult.PartialSuccess;
import com.azzaghanmi.dataimporthub.domain.ImportResult.Success;
import com.azzaghanmi.dataimporthub.domain.JobStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.Duration;
import java.time.LocalDateTime;

/**
 * One import of one file into a dataset, with its status and statistics.
 */
@Entity
@Table(name = "import_jobs")
public class ImportJob {

    private static final int MAX_ERROR_LENGTH = 1000;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "dataset_id")
    private Dataset dataset;

    @Column(nullable = false, length = 255)
    private String fileName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private FileFormat format;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private JobStatus status;

    private int totalRows;
    private int validRows;
    private int rejectedRows;

    @Column(length = MAX_ERROR_LENGTH)
    private String errorMessage;

    @Column(nullable = false)
    private LocalDateTime createdAt;
    private LocalDateTime startedAt;
    private LocalDateTime finishedAt;

    /** Required by JPA. */
    protected ImportJob() {
    }

    public ImportJob(Dataset dataset, String fileName, FileFormat format) {
        this.dataset = dataset;
        this.fileName = fileName;
        this.format = format;
        this.status = JobStatus.PENDING;
        this.createdAt = LocalDateTime.now();
    }

    // ----- Business methods -------------------------------------------------

    public void markRunning() {
        this.status = JobStatus.RUNNING;
        this.startedAt = LocalDateTime.now();
    }

    /**
     * Stores the final result of the import.
     * Java 21 – <b>switch with record patterns</b> on a sealed interface:
     * each case extracts the values it needs, and no default branch is required.
     */
    public void complete(ImportResult result) {
        switch (result) {
            case Success(int total) -> {
                this.status = JobStatus.SUCCESS;
                this.totalRows = total;
                this.validRows = total;
                this.rejectedRows = 0;
                this.errorMessage = null;
            }
            case PartialSuccess(int total, int valid, int rejected, String firstError) -> {
                this.status = JobStatus.PARTIAL;
                this.totalRows = total;
                this.validRows = valid;
                this.rejectedRows = rejected;
                this.errorMessage = truncate(firstError);
            }
            case Failure(String reason) -> {
                this.status = JobStatus.FAILED;
                this.validRows = 0;
                this.errorMessage = truncate(reason);
            }
        }
        this.finishedAt = LocalDateTime.now();
    }

    public void fail(String reason) {
        complete(new Failure(reason));
    }

    /** @return processing time in milliseconds, or null if the job has not finished */
    public Long getDurationMillis() {
        if (startedAt == null || finishedAt == null) {
            return null;
        }
        return Duration.between(startedAt, finishedAt).toMillis();
    }

    private static String truncate(String text) {
        if (text == null || text.length() <= MAX_ERROR_LENGTH) {
            return text;
        }
        return text.substring(0, MAX_ERROR_LENGTH - 3) + "...";
    }

    // ----- Getters -----------------------------------------------------------

    public Long getId() {
        return id;
    }

    public Dataset getDataset() {
        return dataset;
    }

    public String getFileName() {
        return fileName;
    }

    public FileFormat getFormat() {
        return format;
    }

    public JobStatus getStatus() {
        return status;
    }

    public int getTotalRows() {
        return totalRows;
    }

    public int getValidRows() {
        return validRows;
    }

    public int getRejectedRows() {
        return rejectedRows;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getStartedAt() {
        return startedAt;
    }

    public LocalDateTime getFinishedAt() {
        return finishedAt;
    }
}
