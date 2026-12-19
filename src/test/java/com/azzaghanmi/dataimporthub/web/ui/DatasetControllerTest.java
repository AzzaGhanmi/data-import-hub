package com.azzaghanmi.dataimporthub.web.ui;

import com.azzaghanmi.dataimporthub.dto.DatasetForm;
import com.azzaghanmi.dataimporthub.exception.DuplicateDatasetException;
import com.azzaghanmi.dataimporthub.exception.ResourceNotFoundException;
import com.azzaghanmi.dataimporthub.exception.UnsupportedFileException;
import com.azzaghanmi.dataimporthub.model.Dataset;
import com.azzaghanmi.dataimporthub.service.DatasetService;
import com.azzaghanmi.dataimporthub.service.ImportJobService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

/**
 * Tests the Thymeleaf controller: views, model, form validation and redirects.
 */
@WebMvcTest(DatasetController.class)
class DatasetControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private DatasetService datasetService;

    @MockitoBean
    private ImportJobService jobService;

    private Dataset datasetWithId(long id, String name) {
        Dataset dataset = new Dataset(name, null);
        ReflectionTestUtils.setField(dataset, "id", id); // the id is normally set by the database
        return dataset;
    }

    @Test
    void list_shouldShowTheDatasetsView() throws Exception {
        when(datasetService.findAll()).thenReturn(List.of(datasetWithId(1L, "customers")));

        mockMvc.perform(get("/datasets"))
                .andExpect(status().isOk())
                .andExpect(view().name("datasets/list"))
                .andExpect(model().attributeExists("datasets"));
    }

    @Test
    void save_shouldShowTheFormAgain_whenNameIsBlank() throws Exception {
        mockMvc.perform(post("/datasets/save").param("name", "").param("description", "x"))
                .andExpect(status().isOk())
                .andExpect(view().name("datasets/form"))
                .andExpect(model().attributeHasFieldErrors("datasetForm", "name"));

        verify(datasetService, never()).create(any());
    }

    @Test
    void save_shouldRedirectToTheNewDataset() throws Exception {
        when(datasetService.create(any(DatasetForm.class))).thenReturn(datasetWithId(5L, "sales"));

        mockMvc.perform(post("/datasets/save").param("name", "sales"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/datasets/5"))
                .andExpect(flash().attribute("success", "Dataset 'sales' created."));
    }

    @Test
    void save_shouldShowError_whenNameAlreadyExists() throws Exception {
        when(datasetService.create(any(DatasetForm.class))).thenThrow(new DuplicateDatasetException("sales"));

        mockMvc.perform(post("/datasets/save").param("name", "sales"))
                .andExpect(view().name("datasets/form"))
                .andExpect(model().attributeHasFieldErrorCode("datasetForm", "name", "duplicate"));
    }

    @Test
    void detail_shouldReturn404Page_whenDatasetDoesNotExist() throws Exception {
        when(datasetService.findById(42L)).thenThrow(new ResourceNotFoundException("Dataset", 42L));

        mockMvc.perform(get("/datasets/42"))
                .andExpect(status().isNotFound())
                .andExpect(view().name("error/not-found"));
    }

    @Test
    void upload_shouldStartOneJobPerFile() throws Exception {
        MockMultipartFile csv = new MockMultipartFile("files", "a.csv", "text/csv", "id\n1".getBytes());
        MockMultipartFile json = new MockMultipartFile("files", "b.json", "application/json", "[{\"id\":1}]".getBytes());

        mockMvc.perform(multipart("/datasets/{id}/upload", 3L).file(csv).file(json))
                .andExpect(redirectedUrl("/datasets/3"))
                .andExpect(flash().attribute("success", "2 import job(s) started."));

        verify(jobService).startImport(eq(3L), eq("a.csv"), anyString());
        verify(jobService).startImport(eq(3L), eq("b.json"), anyString());
    }

    @Test
    void upload_shouldReportUnsupportedFiles() throws Exception {
        MockMultipartFile pdf = new MockMultipartFile("files", "report.pdf", "application/pdf", "x".getBytes());
        when(jobService.startImport(anyLong(), eq("report.pdf"), anyString()))
                .thenThrow(new UnsupportedFileException("report.pdf", "only .csv and .json files are supported"));

        mockMvc.perform(multipart("/datasets/{id}/upload", 3L).file(pdf))
                .andExpect(redirectedUrl("/datasets/3"))
                .andExpect(flash().attributeExists("errors"));
    }
}
