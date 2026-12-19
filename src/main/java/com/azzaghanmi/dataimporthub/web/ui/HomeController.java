package com.azzaghanmi.dataimporthub.web.ui;

import com.azzaghanmi.dataimporthub.service.ImportJobService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Dashboard (home page).
 */
@Controller
public class HomeController {

    private final ImportJobService jobService;

    public HomeController(ImportJobService jobService) {
        this.jobService = jobService;
    }

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("stats", jobService.stats());
        model.addAttribute("recentJobs", jobService.findRecent());
        return "index";
    }
}
