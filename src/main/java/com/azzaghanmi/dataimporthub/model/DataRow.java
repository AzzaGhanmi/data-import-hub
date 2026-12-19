package com.azzaghanmi.dataimporthub.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

/**
 * One valid row of an imported file, stored as a JSON object string.
 */
@Entity
@Table(name = "data_rows")
public class DataRow {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "job_id")
    @OnDelete(action = OnDeleteAction.CASCADE) // deleting a job deletes its rows (database level)
    private ImportJob job;

    @Column(nullable = false)
    private int rowNumber;

    @Column(nullable = false, length = 4000)
    private String content;

    /** Required by JPA. */
    protected DataRow() {
    }

    public DataRow(ImportJob job, int rowNumber, String content) {
        this.job = job;
        this.rowNumber = rowNumber;
        this.content = content;
    }

    public Long getId() {
        return id;
    }

    public ImportJob getJob() {
        return job;
    }

    public int getRowNumber() {
        return rowNumber;
    }

    public String getContent() {
        return content;
    }
}
