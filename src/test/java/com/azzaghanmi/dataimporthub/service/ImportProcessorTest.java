package com.azzaghanmi.dataimporthub.service;

import com.azzaghanmi.dataimporthub.domain.CsvSource;
import com.azzaghanmi.dataimporthub.domain.FileFormat;
import com.azzaghanmi.dataimporthub.domain.JobStatus;
import com.azzaghanmi.dataimporthub.domain.ParseOutcome.ParsedRow;
import com.azzaghanmi.dataimporthub.domain.ParseOutcome.RejectedRow;
import com.azzaghanmi.dataimporthub.model.DataRow;
import com.azzaghanmi.dataimporthub.model.Dataset;
import com.azzaghanmi.dataimporthub.model.ImportJob;
import com.azzaghanmi.dataimporthub.parser.FileParser;
import com.azzaghanmi.dataimporthub.parser.ParserRegistry;
import com.azzaghanmi.dataimporthub.repository.DataRowRepository;
import com.azzaghanmi.dataimporthub.repository.ImportJobRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/**
 * Unit tests with Mockito: the repositories and the parser are mocks,
 * so only the logic of ImportProcessor is tested.
 */
@ExtendWith(MockitoExtension.class)
class ImportProcessorTest {

    private static final Long JOB_ID = 1L;

    @Mock
    private ImportJobRepository jobRepository;

    @Mock
    private DataRowRepository dataRowRepository;

    @Mock
    private ParserRegistry parserRegistry;

    @Mock
    private FileParser parser;

    @InjectMocks
    private ImportProcessor processor;

    @Captor
    private ArgumentCaptor<List<DataRow>> rowsCaptor;

    private ImportJob job;
    private CsvSource source;

    @BeforeEach
    void setUp() {
        job = new ImportJob(new Dataset("customers", null), "customers.csv", FileFormat.CSV);
        source = new CsvSource("customers.csv", "id\n1\n2", ',');
    }

    private void jobExists() {
        when(jobRepository.findById(JOB_ID)).thenReturn(Optional.of(job));
        when(jobRepository.save(any(ImportJob.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(parserRegistry.parserFor(source)).thenReturn(parser);
    }

    @Test
    void process_shouldSaveRowsAndMarkSuccess() {
        jobExists();
        when(parser.parse(source)).thenReturn(List.of(new ParsedRow(2, "{\"id\":\"1\"}"), new ParsedRow(3, "{\"id\":\"2\"}")));

        processor.process(JOB_ID, source);

        verify(dataRowRepository).saveAll(rowsCaptor.capture());
        assertThat(rowsCaptor.getValue())
                .hasSize(2)
                .extracting(DataRow::getRowNumber)
                .containsExactly(2, 3);
        assertThat(job.getStatus()).isEqualTo(JobStatus.SUCCESS);
        assertThat(job.getValidRows()).isEqualTo(2);
        assertThat(job.getFinishedAt()).isNotNull();
        verify(jobRepository, times(2)).save(job); // RUNNING, then final status
    }

    @Test
    void process_shouldMarkPartial_whenSomeRowsAreRejected() {
        jobExists();
        when(parser.parse(source)).thenReturn(List.of(new ParsedRow(2, "{}"), new RejectedRow(3, "bad value")));

        processor.process(JOB_ID, source);

        verify(dataRowRepository).saveAll(rowsCaptor.capture());
        assertThat(rowsCaptor.getValue()).hasSize(1);
        assertThat(job.getStatus()).isEqualTo(JobStatus.PARTIAL);
        assertThat(job.getRejectedRows()).isEqualTo(1);
        assertThat(job.getErrorMessage()).isEqualTo("Row 3: bad value");
    }

    @Test
    void process_shouldMarkFailed_andSaveNoRow_whenEveryRowIsRejected() {
        jobExists();
        when(parser.parse(source)).thenReturn(List.of(new RejectedRow(2, "bad value")));

        processor.process(JOB_ID, source);

        verify(dataRowRepository, never()).saveAll(anyList());
        assertThat(job.getStatus()).isEqualTo(JobStatus.FAILED);
    }

    @Test
    void process_shouldMarkFailed_whenTheParserThrows() {
        jobExists();
        when(parser.parse(source)).thenThrow(new IllegalStateException("disk error"));

        processor.process(JOB_ID, source);

        assertThat(job.getStatus()).isEqualTo(JobStatus.FAILED);
        assertThat(job.getErrorMessage()).contains("disk error");
    }

    @Test
    void process_shouldDoNothing_whenTheJobDoesNotExist() {
        when(jobRepository.findById(JOB_ID)).thenReturn(Optional.empty());

        processor.process(JOB_ID, source);

        verifyNoInteractions(parserRegistry, dataRowRepository);
        verify(jobRepository, never()).save(any());
    }
}
