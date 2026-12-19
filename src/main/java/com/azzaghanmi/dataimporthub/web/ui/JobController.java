package com.azzaghanmi.dataimporthub.web.ui;

import com.azzaghanmi.dataimporthub.model.ImportJob;
import com.azzaghanmi.dataimporthub.service.ImportJobService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * MVC controller for the import job pages (templates/jobs).
 */
@Controller
@RequestMapping("/jobs")
public class JobController {

    private final ImportJobService jobService;

    public JobController(ImportJobService jobService) {
        this.jobService = jobService;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("jobs", jobService.findAll());
        return "jobs/list";
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        ImportJob job = jobService.findById(id);
        model.addAttribute("job", job);
        model.addAttribute("rows", jobService.previewRows(id));
        return "jobs/detail";
    }
}
