package com.azzaghanmi.dataimporthub;

import com.azzaghanmi.dataimporthub.domain.JobStatus;
import com.azzaghanmi.dataimporthub.dto.DatasetForm;
import com.azzaghanmi.dataimporthub.model.Dataset;
import com.azzaghanmi.dataimporthub.model.DataRow;
import com.azzaghanmi.dataimporthub.model.ImportJob;
import com.azzaghanmi.dataimporthub.service.DatasetService;
import com.azzaghanmi.dataimporthub.service.ImportJobService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration test: the whole application starts (Spring context + in-memory H2).
 * A real file goes through service → virtual thread → parser → database.
 */
@SpringBootTest
class ImportFlowIntegrationTest {

    @Autowired
    private DatasetService datasetService;

    @Autowired
    private ImportJobService jobService;

    @Test
    void csvImport_shouldEndAsPartial_andStoreValidRows() throws InterruptedException {
        Dataset dataset = datasetService.create(new DatasetForm("integration-customers", "test"));
        String csv = """
                id,name,city
                1,Alice,Tunis
                2,Bob
                3,Chloe,Sfax
                """;

        ImportJob started = jobService.startImport(dataset.getId(), "customers.csv", csv);
        ImportJob finished = waitUntilFinished(started.getId());

        assertThat(finished.getStatus()).isEqualTo(JobStatus.PARTIAL);
        assertThat(finished.getValidRows()).isEqualTo(2);
        assertThat(finished.getRejectedRows()).isEqualTo(1);

        List<DataRow> rows = jobService.previewRows(finished.getId());
        assertThat(rows).extracting(DataRow::getRowNumber).containsExactly(2, 4);
        assertThat(rows.getFirst().getContent()).isEqualTo("{\"id\":\"1\",\"name\":\"Alice\",\"city\":\"Tunis\"}");
    }

    @Test
    void jsonImport_shouldSucceed() throws InterruptedException {
        Dataset dataset = datasetService.create(new DatasetForm("integration-products", null));

        ImportJob started = jobService.startImport(dataset.getId(), "products.json",
                "[{\"id\":1,\"name\":\"Laptop\"},{\"id\":2,\"name\":\"Phone\"}]");
        ImportJob finished = waitUntilFinished(started.getId());

        assertThat(finished.getStatus()).isEqualTo(JobStatus.SUCCESS);
        assertThat(jobService.previewRows(finished.getId())).hasSize(2);
    }

    /** The import runs on another (virtual) thread: we poll until it is done (max 5 s). */
    private ImportJob waitUntilFinished(Long jobId) throws InterruptedException {
        for (int attempt = 0; attempt < 50; attempt++) {
            ImportJob job = jobService.findById(jobId);
            if (!job.getStatus().isActive()) {
                return job;
            }
            Thread.sleep(100);
        }
        throw new AssertionError("The import job did not finish in time");
    }
}
