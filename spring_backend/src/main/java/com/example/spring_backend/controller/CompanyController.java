package com.example.spring_backend.controller;

import com.example.spring_backend.dto.AuthDtos.ApplicationResponse;
import com.example.spring_backend.dto.AuthDtos.CompanyProfileRequest;
import com.example.spring_backend.dto.AuthDtos.CompanyProfileResponse;
import com.example.spring_backend.dto.AuthDtos.InterviewRequest;
import com.example.spring_backend.dto.AuthDtos.InterviewResponse;
import com.example.spring_backend.dto.AuthDtos.InternshipRequest;
import com.example.spring_backend.dto.AuthDtos.InternshipResponse;
import com.example.spring_backend.dto.AuthDtos.StatusUpdateRequest;
import com.example.spring_backend.service.CompanyService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/company")
@RequiredArgsConstructor
public class CompanyController {
    private final CompanyService companyService;

    @GetMapping("/profile")
    public CompanyProfileResponse profile() {
        return companyService.profile();
    }

    @PutMapping("/profile")
    public CompanyProfileResponse updateProfile(@Valid @RequestBody CompanyProfileRequest request) {
        return companyService.updateProfile(request);
    }

    @PostMapping("/internship")
    @ResponseStatus(HttpStatus.CREATED)
    public InternshipResponse postInternship(@Valid @RequestBody InternshipRequest request) {
        return companyService.postInternship(request);
    }

    @GetMapping("/internships")
    public List<InternshipResponse> internships() {
        return companyService.internships();
    }

    @GetMapping("/applications")
    public List<ApplicationResponse> applications() {
        return companyService.applications();
    }

    @PutMapping("/application/status")
    public ApplicationResponse updateApplicationStatus(@Valid @RequestBody StatusUpdateRequest request) {
        return companyService.updateApplicationStatus(request);
    }

    @PostMapping("/interviews")
    @ResponseStatus(HttpStatus.CREATED)
    public InterviewResponse scheduleInterview(@Valid @RequestBody InterviewRequest request) {
        return companyService.scheduleInterview(request);
    }
}
