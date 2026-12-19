package com.azzaghanmi.dataimporthub.service;

import com.azzaghanmi.dataimporthub.dto.DatasetForm;
import com.azzaghanmi.dataimporthub.exception.DuplicateDatasetException;
import com.azzaghanmi.dataimporthub.exception.ResourceNotFoundException;
import com.azzaghanmi.dataimporthub.model.Dataset;
import com.azzaghanmi.dataimporthub.repository.DatasetRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DatasetServiceImplTest {

    @Mock
    private DatasetRepository datasetRepository;

    @InjectMocks
    private DatasetServiceImpl datasetService;

    @Captor
    private ArgumentCaptor<Dataset> datasetCaptor;

    @Test
    void create_shouldSaveTrimmedValues() {
        when(datasetRepository.existsByNameIgnoreCase("sales")).thenReturn(false);
        when(datasetRepository.save(any(Dataset.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Dataset created = datasetService.create(new DatasetForm("  sales ", " Sales of 2026 "));

        verify(datasetRepository).save(datasetCaptor.capture());
        assertThat(datasetCaptor.getValue().getName()).isEqualTo("sales");
        assertThat(datasetCaptor.getValue().getDescription()).isEqualTo("Sales of 2026");
        assertThat(created.getCreatedAt()).isNotNull();
    }

    @Test
    void create_shouldRefuseDuplicateName() {
        when(datasetRepository.existsByNameIgnoreCase("sales")).thenReturn(true);

        assertThatThrownBy(() -> datasetService.create(new DatasetForm("sales", null)))
                .isInstanceOf(DuplicateDatasetException.class)
                .hasMessageContaining("sales");
        verify(datasetRepository, never()).save(any());
    }

    @Test
    void findById_shouldThrow_whenDatasetDoesNotExist() {
        when(datasetRepository.findById(9L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> datasetService.findById(9L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Dataset with id 9 was not found");
    }

    @Test
    void delete_shouldDeleteTheDataset() {
        Dataset dataset = new Dataset("sales", null);
        when(datasetRepository.findById(1L)).thenReturn(Optional.of(dataset));

        datasetService.delete(1L);

        verify(datasetRepository).delete(dataset);
    }
}
