package com.azzaghanmi.dataimporthub.web.api;

import com.azzaghanmi.dataimporthub.domain.FileFormat;
import com.azzaghanmi.dataimporthub.domain.ImportResult;
import com.azzaghanmi.dataimporthub.exception.ResourceNotFoundException;
import com.azzaghanmi.dataimporthub.model.Dataset;
import com.azzaghanmi.dataimporthub.model.ImportJob;
import com.azzaghanmi.dataimporthub.service.DatasetService;
import com.azzaghanmi.dataimporthub.service.ImportJobService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Web-layer test: only the REST controller is started, the services are mocks.
 * {@code @MockitoBean} replaces {@code @MockBean}, which was removed in Spring Boot 4.
 */
@WebMvcTest(ImportApiController.class)
class ImportApiControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ImportJobService jobService;

    @MockitoBean
    private DatasetService datasetService;

    private ImportJob sampleJob() {
        ImportJob job = new ImportJob(new Dataset("customers", "CRM export"), "customers.csv", FileFormat.CSV);
        job.markRunning();
        job.complete(new ImportResult.Success(3));
        return job;
    }

    @Test
    void getJob_shouldReturn200_withJobAsJson() throws Exception {
        when(jobService.findById(7L)).thenReturn(sampleJob());

        mockMvc.perform(get("/api/jobs/{id}", 7L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fileName").value("customers.csv"))
                .andExpect(jsonPath("$.datasetName").value("customers"))
                .andExpect(jsonPath("$.status").value("SUCCESS"))
                .andExpect(jsonPath("$.validRows").value(3));

        verify(jobService, times(1)).findById(7L);
        verifyNoMoreInteractions(jobService);
    }

    @Test
    void getJob_shouldReturn404_whenNotFound() throws Exception {
        when(jobService.findById(99L)).thenThrow(new ResourceNotFoundException("Import job", 99L));

        // Same style as in class: get the MvcResult, then check it with AssertJ
        MvcResult result = mockMvc.perform(get("/api/jobs/{id}", 99L)).andReturn();

        assertThat(result.getResponse().getStatus()).isEqualTo(HttpStatus.NOT_FOUND.value());
        assertThat(result.getResponse().getContentAsString()).contains("Import job with id 99 was not found");
        verify(jobService, times(1)).findById(99L);
    }

    @Test
    void getDatasets_shouldReturnTheList() throws Exception {
        when(datasetService.findAll()).thenReturn(List.of(new Dataset("customers", null), new Dataset("sales", null)));

        mockMvc.perform(get("/api/datasets"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[1].name").value("sales"));
    }
}
