package com.azzaghanmi.dataimporthub.repository;

import com.azzaghanmi.dataimporthub.model.DataRow;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DataRowRepository extends JpaRepository<DataRow, Long> {

    /** "JobId" means the property path job.id */
    List<DataRow> findTop50ByJobIdOrderByRowNumberAsc(Long jobId);
}
