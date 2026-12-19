package com.azzaghanmi.dataimporthub.domain;

/**
 * Java 25 – <b>Scoped Values</b> (JEP 506).
 *
 * <p>While a job is being processed, its id is bound to {@link #CURRENT_JOB_ID}.
 * Any code called during the import (parsers, logs...) can read it
 * without receiving it as a method parameter. When the import ends, the value
 * is automatically unbound.</p>
 */
public final class ImportContext {

    public static final ScopedValue<Long> CURRENT_JOB_ID = ScopedValue.newInstance();

    private ImportContext() {
    }

    /** @return a short label such as "[job 12]" for log messages */
    public static String label() {
        return CURRENT_JOB_ID.isBound() ? "[job " + CURRENT_JOB_ID.get() + "]" : "[no job]";
    }
}
