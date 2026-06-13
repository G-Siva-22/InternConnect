package com.example.spring_backend.service;

import com.example.spring_backend.dto.AuthDtos.ApplicationResponse;
import com.example.spring_backend.dto.AuthDtos.CompanyProfileRequest;
import com.example.spring_backend.dto.AuthDtos.CompanyProfileResponse;
import com.example.spring_backend.dto.AuthDtos.InterviewRequest;
import com.example.spring_backend.dto.AuthDtos.InterviewResponse;
import com.example.spring_backend.dto.AuthDtos.InternshipRequest;
import com.example.spring_backend.dto.AuthDtos.InternshipResponse;
import com.example.spring_backend.dto.AuthDtos.StatusUpdateRequest;
import com.example.spring_backend.exception.ResourceNotFoundException;
import com.example.spring_backend.model.Application;
import com.example.spring_backend.model.Company;
import com.example.spring_backend.model.Interview;
import com.example.spring_backend.repository.ApplicationRepository;
import com.example.spring_backend.repository.CompanyRepository;
import com.example.spring_backend.repository.InterviewRepository;
import com.example.spring_backend.repository.InternshipRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CompanyService {
    private final CurrentUserService currentUserService;
    private final CompanyRepository companyRepository;
    private final InternshipRepository internshipRepository;
    private final ApplicationRepository applicationRepository;
    private final InterviewRepository interviewRepository;
    private final NotificationService notificationService;

    public CompanyProfileResponse profile() {
        return DtoMapper.company(currentCompany());
    }

    @Transactional
    public CompanyProfileResponse updateProfile(CompanyProfileRequest request) {
        Company company = currentCompany();
        company.getUser().setName(request.companyName());
        company.setCompanyName(request.companyName());
        company.setLocation(request.location());
        company.setWebsite(request.website());
        company.setDescription(request.description());
        return DtoMapper.company(companyRepository.save(company));
    }

    @Transactional
    public InternshipResponse postInternship(InternshipRequest request) {
        var internship = com.example.spring_backend.model.Internship.builder()
            .company(currentCompany())
            .title(request.title())
            .description(request.description())
            .requirements(request.requirements())
            .location(request.location())
            .industryType(request.industryType())
            .duration(request.duration())
            .stipend(request.stipend())
            .deadline(request.deadline())
            .build();
        return DtoMapper.internship(internshipRepository.save(internship));
    }

    public List<InternshipResponse> internships() {
        return internshipRepository.findByCompanyOrderByCreatedAtDesc(currentCompany())
            .stream()
            .map(DtoMapper::internship)
            .toList();
    }

    public List<ApplicationResponse> applications() {
        return applicationRepository.findByInternshipCompanyOrderByAppliedDateDesc(currentCompany())
            .stream()
            .map(DtoMapper::application)
            .toList();
    }

    @Transactional
    public ApplicationResponse updateApplicationStatus(StatusUpdateRequest request) {
        Company company = currentCompany();
        Application application = applicationRepository.findById(request.applicationId())
            .orElseThrow(() -> new ResourceNotFoundException("Application not found"));
        ensureCompanyOwnsApplication(company, application);
        application.setStatus(request.status());
        notificationService.notify(
            application.getStudent().getUser(),
            "Your application for " + application.getInternship().getTitle() + " is now " + request.status().name()
        );
        return DtoMapper.application(applicationRepository.save(application));
    }

    @Transactional
    public InterviewResponse scheduleInterview(InterviewRequest request) {
        Company company = currentCompany();
        Application application = applicationRepository.findById(request.applicationId())
            .orElseThrow(() -> new ResourceNotFoundException("Application not found"));
        ensureCompanyOwnsApplication(company, application);

        Interview interview = interviewRepository.findByApplication(application)
            .orElseGet(() -> Interview.builder().application(application).build());
        interview.setScheduledAt(request.scheduledAt());
        interview.setMeetingLink(request.meetingLink());
        interview.setNotes(request.notes());

        notificationService.notify(
            application.getStudent().getUser(),
            "Interview scheduled for " + application.getInternship().getTitle() + " on " + request.scheduledAt()
        );
        return DtoMapper.interview(interviewRepository.save(interview));
    }

    private void ensureCompanyOwnsApplication(Company company, Application application) {
        if (!application.getInternship().getCompany().getCompanyId().equals(company.getCompanyId())) {
            throw new ResourceNotFoundException("Application not found");
        }
    }

    Company currentCompany() {
        return companyRepository.findByUser(currentUserService.currentUser())
            .orElseThrow(() -> new ResourceNotFoundException("Company profile not found"));
    }
}
