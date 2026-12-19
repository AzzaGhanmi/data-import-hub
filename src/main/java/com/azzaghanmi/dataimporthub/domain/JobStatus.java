package com.azzaghanmi.dataimporthub.domain;

/**
 * Life cycle of an import job.
 * <pre>
 * PENDING -> RUNNING -> SUCCESS | PARTIAL | FAILED
 * </pre>
 */
public enum JobStatus {
    PENDING,
    RUNNING,
    SUCCESS,
    PARTIAL,
    FAILED;

    /** @return true while the job has not reached a final state */
    public boolean isActive() {
        return this == PENDING || this == RUNNING;
    }
}
