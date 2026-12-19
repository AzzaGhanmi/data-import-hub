package com.azzaghanmi.dataimporthub.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Java 21 – <b>Virtual Threads</b>.
 *
 * <p>Every import job runs in its own virtual thread ("one task → one virtual thread").
 * Virtual threads are cheap, so many files can be imported at the same time
 * without blocking the web request that uploaded them.</p>
 */
@Configuration
public class ImportExecutorConfig {

    public static final String IMPORT_EXECUTOR = "importExecutor";

    @Bean(name = IMPORT_EXECUTOR, destroyMethod = "close")
    public ExecutorService importExecutor() {
        return Executors.newVirtualThreadPerTaskExecutor();
    }
}
