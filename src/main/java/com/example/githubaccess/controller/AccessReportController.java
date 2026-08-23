package com.example.githubaccess.controller;

import javax.validation.constraints.Pattern;

import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.githubaccess.dto.AccessReportResponse;
import com.example.githubaccess.service.AccessReportService;

@RestController
@RequestMapping("/api/organizations")
@Validated
public class AccessReportController {

    private final AccessReportService service;

    public AccessReportController(
            AccessReportService service) {
        this.service = service;
    }

    @GetMapping("/{organization}/access-report")
    public AccessReportResponse accessReport(
            @PathVariable
            @Pattern(
                    regexp = "^[A-Za-z0-9_.-]+$",
                    message = "Invalid organization name")
            String organization) {

        return service.generate(organization);
    }
}
