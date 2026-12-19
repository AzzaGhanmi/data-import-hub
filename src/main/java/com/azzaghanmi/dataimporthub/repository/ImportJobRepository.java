package com.azzaghanmi.dataimporthub.repository;

import com.azzaghanmi.dataimporthub.domain.JobStatus;
import com.azzaghanmi.dataimporthub.model.ImportJob;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ImportJobRepository extends JpaRepository<ImportJob, Long> {

    List<ImportJob> findAllByOrderByCreatedAtDesc();

    List<ImportJob> findTop5ByOrderByCreatedAtDesc();

    long countByStatus(JobStatus status);
}
