package com.azzaghanmi.dataimporthub.repository;

import com.azzaghanmi.dataimporthub.model.Dataset;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Spring Data generates the SQL queries from the method names.
 */
public interface DatasetRepository extends JpaRepository<Dataset, Long> {

    boolean existsByNameIgnoreCase(String name);

    List<Dataset> findAllByOrderByCreatedAtDesc();
}
