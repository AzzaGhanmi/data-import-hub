package com.azzaghanmi.dataimporthub.service;

import com.azzaghanmi.dataimporthub.dto.DatasetForm;
import com.azzaghanmi.dataimporthub.exception.DuplicateDatasetException;
import com.azzaghanmi.dataimporthub.exception.ResourceNotFoundException;
import com.azzaghanmi.dataimporthub.model.Dataset;
import com.azzaghanmi.dataimporthub.repository.DatasetRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class DatasetServiceImpl implements DatasetService {

    private final DatasetRepository datasetRepository;

    /** Constructor injection: Spring provides the repository (IoC / DI). */
    public DatasetServiceImpl(DatasetRepository datasetRepository) {
        this.datasetRepository = datasetRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Dataset> findAll() {
        return datasetRepository.findAllByOrderByCreatedAtDesc();
    }

    @Override
    @Transactional(readOnly = true)
    public Dataset findById(Long id) {
        return datasetRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Dataset", id));
    }

    @Override
    @Transactional
    public Dataset create(DatasetForm form) {
        String name = form.getName().strip();
        if (datasetRepository.existsByNameIgnoreCase(name)) {
            throw new DuplicateDatasetException(name);
        }
        String description = form.getDescription() == null ? null : form.getDescription().strip();
        return datasetRepository.save(new Dataset(name, description));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Dataset dataset = findById(id);
        datasetRepository.delete(dataset);
    }
}
