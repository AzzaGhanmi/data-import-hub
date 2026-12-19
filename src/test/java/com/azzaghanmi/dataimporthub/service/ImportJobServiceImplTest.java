package com.azzaghanmi.dataimporthub.service;

import com.azzaghanmi.dataimporthub.domain.CsvSource;
import com.azzaghanmi.dataimporthub.domain.FileFormat;
import com.azzaghanmi.dataimporthub.domain.ImportSource;
import com.azzaghanmi.dataimporthub.domain.JobStatus;
import com.azzaghanmi.dataimporthub.exception.ResourceNotFoundException;
import com.azzaghanmi.dataimporthub.exception.UnsupportedFileException;
import com.azzaghanmi.dataimporthub.model.Dataset;
import com.azzaghanmi.dataimporthub.model.ImportJob;
import com.azzaghanmi.dataimporthub.repository.DataRowRepository;
import com.azzaghanmi.dataimporthub.repository.DatasetRepository;
import com.azzaghanmi.dataimporthub.repository.ImportJobRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.concurrent.ExecutorService;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ImportJobServiceImplTest {

    @Mock
    private DatasetRepository datasetRepository;
    @Mock
    private ImportJobRepository jobRepository;
    @Mock
    private DataRowRepository dataRowRepository;
    @Mock
    private ImportProcessor importProcessor;
    @Mock
    private ExecutorService importExecutor;

    private ImportJobServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new ImportJobServiceImpl(datasetRepository, jobRepository, dataRowRepository,
                importProcessor, importExecutor);
    }

    @Test
    void startImport_shouldSavePendingJob_andRunItOnTheExecutor() {
        when(datasetRepository.findById(1L)).thenReturn(Optional.of(new Dataset("customers", null)));
        when(jobRepository.save(any(ImportJob.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ImportJob job = service.startImport(1L, "customers.csv", "id\n1");

        assertThat(job.getStatus()).isEqualTo(JobStatus.PENDING);
        assertThat(job.getFormat()).isEqualTo(FileFormat.CSV);

        // The task given to the executor must call the processor
        ArgumentCaptor<Runnable> taskCaptor = ArgumentCaptor.forClass(Runnable.class);
        verify(importExecutor).execute(taskCaptor.capture());
        taskCaptor.getValue().run();

        ArgumentCaptor<ImportSource> sourceCaptor = ArgumentCaptor.forClass(ImportSource.class);
        verify(importProcessor).process(eq(job.getId()), sourceCaptor.capture());
        assertThat(sourceCaptor.getValue()).isInstanceOf(CsvSource.class);
    }

    @Test
    void startImport_shouldRefuseUnsupportedFile_withoutCreatingJob() {
        when(datasetRepository.findById(1L)).thenReturn(Optional.of(new Dataset("customers", null)));

        assertThatThrownBy(() -> service.startImport(1L, "photo.png", "..."))
                .isInstanceOf(UnsupportedFileException.class);
        verify(jobRepository, never()).save(any());
        verifyNoInteractions(importExecutor);
    }

    @Test
    void startImport_shouldFail_whenDatasetDoesNotExist() {
        when(datasetRepository.findById(5L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.startImport(5L, "a.csv", "id"))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void stats_shouldCombineRepositoryCounts() {
        when(datasetRepository.count()).thenReturn(2L);
        when(jobRepository.count()).thenReturn(5L);
        when(jobRepository.countByStatus(JobStatus.SUCCESS)).thenReturn(3L);
        when(jobRepository.countByStatus(JobStatus.PARTIAL)).thenReturn(1L);
        when(jobRepository.countByStatus(JobStatus.FAILED)).thenReturn(1L);
        when(dataRowRepository.count()).thenReturn(120L);

        assertThat(service.stats())
                .extracting("datasets", "jobs", "successfulJobs", "importedRows")
                .containsExactly(2L, 5L, 3L, 120L);
    }
}
