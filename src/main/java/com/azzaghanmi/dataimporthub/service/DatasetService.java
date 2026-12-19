package com.azzaghanmi.dataimporthub.service;

import com.azzaghanmi.dataimporthub.dto.DatasetForm;
import com.azzaghanmi.dataimporthub.model.Dataset;

import java.util.List;

/**
 * Use cases about datasets.
 *
 * <p>SOLID – <b>DIP</b>: controllers depend on this interface, not on the implementation.</p>
 */
public interface DatasetService {

    List<Dataset> findAll();

    Dataset findById(Long id);

    Dataset create(DatasetForm form);

    void delete(Long id);
}
