package com.example.spring_backend.controller;

import com.example.spring_backend.dto.AuthDtos.ApplicationResponse;
import com.example.spring_backend.dto.AuthDtos.ApplyRequest;
import com.example.spring_backend.service.ApplicationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/applications")
@RequiredArgsConstructor
public class ApplicationController {
    private final ApplicationService applicationService;

    @PostMapping("/apply/{id}")
    @ResponseStatus(HttpStatus.CREATED)
    public ApplicationResponse apply(@PathVariable Long id, @RequestBody(required = false) ApplyRequest request) {
        return applicationService.apply(id, request);
    }
}
