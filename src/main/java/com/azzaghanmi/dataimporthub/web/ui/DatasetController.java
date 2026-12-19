package com.azzaghanmi.dataimporthub.web.ui;

import com.azzaghanmi.dataimporthub.dto.DatasetForm;
import com.azzaghanmi.dataimporthub.exception.DuplicateDatasetException;
import com.azzaghanmi.dataimporthub.exception.UnsupportedFileException;
import com.azzaghanmi.dataimporthub.model.Dataset;
import com.azzaghanmi.dataimporthub.service.DatasetService;
import com.azzaghanmi.dataimporthub.service.ImportJobService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * MVC controller for the dataset pages (Thymeleaf views in templates/datasets).
 */
@Controller
@RequestMapping("/datasets")
public class DatasetController {

    private final DatasetService datasetService;
    private final ImportJobService jobService;

    public DatasetController(DatasetService datasetService, ImportJobService jobService) {
        this.datasetService = datasetService;
        this.jobService = jobService;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("datasets", datasetService.findAll());
        return "datasets/list";
    }

    @GetMapping("/new")
    public String showForm(Model model) {
        model.addAttribute("datasetForm", new DatasetForm());
        return "datasets/form";
    }

    @PostMapping("/save")
    public String save(@Valid @ModelAttribute("datasetForm") DatasetForm form,
                       BindingResult result,
                       RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return "datasets/form";
        }
        try {
            Dataset dataset = datasetService.create(form);
            redirectAttributes.addFlashAttribute("success", "Dataset '" + dataset.getName() + "' created.");
            return "redirect:/datasets/" + dataset.getId();
        } catch (DuplicateDatasetException e) {
            result.rejectValue("name", "duplicate", e.getMessage());
            return "datasets/form";
        }
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        Dataset dataset = datasetService.findById(id);
        model.addAttribute("dataset", dataset);
        model.addAttribute("jobs", dataset.getJobs());
        model.addAttribute("hasActiveJobs",
                dataset.getJobs().stream().anyMatch(job -> job.getStatus().isActive()));
        return "datasets/detail";
    }

    /**
     * Receives one or several files. Each file becomes an import job
     * processed on its own virtual thread.
     */
    @PostMapping("/{id}/upload")
    public String upload(@PathVariable Long id,
                         @RequestParam(name = "files", required = false) List<MultipartFile> files,
                         RedirectAttributes redirectAttributes) {
        List<String> errors = new ArrayList<>();
        int started = 0;

        if (files != null) {
            for (MultipartFile file : files) {
                if (file.isEmpty()) {
                    continue;
                }
                try {
                    String content = new String(file.getBytes(), StandardCharsets.UTF_8);
                    jobService.startImport(id, file.getOriginalFilename(), content);
                    started++;
                } catch (UnsupportedFileException e) {
                    errors.add(e.getMessage());
                } catch (IOException e) {
                    errors.add("Could not read '" + file.getOriginalFilename() + "'");
                }
            }
        }

        if (started > 0) {
            redirectAttributes.addFlashAttribute("success", started + " import job(s) started.");
        }
        if (started == 0 && errors.isEmpty()) {
            errors.add("Please choose at least one non-empty file.");
        }
        if (!errors.isEmpty()) {
            redirectAttributes.addFlashAttribute("errors", errors);
        }
        return "redirect:/datasets/" + id;
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        datasetService.delete(id);
        redirectAttributes.addFlashAttribute("success", "Dataset deleted.");
        return "redirect:/datasets";
    }
}
