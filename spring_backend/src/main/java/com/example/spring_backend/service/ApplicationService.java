package com.example.spring_backend.service;

import com.example.spring_backend.dto.AuthDtos.ApplicationResponse;
import com.example.spring_backend.dto.AuthDtos.ApplyRequest;
import com.example.spring_backend.exception.BadRequestException;
import com.example.spring_backend.exception.ResourceNotFoundException;
import com.example.spring_backend.model.Application;
import com.example.spring_backend.repository.ApplicationRepository;
import com.example.spring_backend.repository.InternshipRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ApplicationService {
    private final StudentService studentService;
    private final InternshipRepository internshipRepository;
    private final ApplicationRepository applicationRepository;
    private final NotificationService notificationService;

    @Transactional
    public ApplicationResponse apply(Long internshipId, ApplyRequest request) {
        var student = studentService.currentStudent();
        var internship = internshipRepository.findById(internshipId)
            .filter(item -> item.isActive())
            .orElseThrow(() -> new ResourceNotFoundException("Internship not found"));

        if (applicationRepository.existsByStudentAndInternship(student, internship)) {
            throw new BadRequestException("You have already applied for this internship");
        }

        Application application = applicationRepository.save(Application.builder()
            .student(student)
            .internship(internship)
            .coverLetter(request == null ? null : request.coverLetter())
            .build());

        notificationService.notify(
            internship.getCompany().getUser(),
            student.getUser().getName() + " applied for " + internship.getTitle()
        );
        return DtoMapper.application(application);
    }
}
