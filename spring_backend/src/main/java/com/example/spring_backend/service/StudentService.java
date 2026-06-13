package com.example.spring_backend.service;

import com.example.spring_backend.dto.AuthDtos.ApplicationResponse;
import com.example.spring_backend.dto.AuthDtos.StudentProfileRequest;
import com.example.spring_backend.dto.AuthDtos.StudentProfileResponse;
import com.example.spring_backend.exception.BadRequestException;
import com.example.spring_backend.exception.ResourceNotFoundException;
import com.example.spring_backend.model.Student;
import com.example.spring_backend.repository.ApplicationRepository;
import com.example.spring_backend.repository.StudentRepository;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor
public class StudentService {
    private final CurrentUserService currentUserService;
    private final StudentRepository studentRepository;
    private final ApplicationRepository applicationRepository;

    @Value("${app.upload-dir}")
    private String uploadDir;

    public StudentProfileResponse profile() {
        return DtoMapper.student(currentStudent());
    }

    @Transactional
    public StudentProfileResponse update(StudentProfileRequest request) {
        Student student = currentStudent();
        student.getUser().setName(request.name());
        student.setPhone(request.phone());
        student.setCollege(request.college());
        student.setDepartment(request.department());
        student.setSkills(request.skills());
        student.setProfilePhoto(request.profilePhoto());
        return DtoMapper.student(studentRepository.save(student));
    }

    @Transactional
    public StudentProfileResponse uploadResume(MultipartFile file) {
        if (file.isEmpty() || file.getOriginalFilename() == null || !file.getOriginalFilename().toLowerCase().endsWith(".pdf")) {
            throw new BadRequestException("Resume must be a PDF file");
        }

        try {
            Path resumeDir = Path.of(uploadDir, "resumes");
            Files.createDirectories(resumeDir);
            String filename = UUID.randomUUID() + ".pdf";
            Path target = resumeDir.resolve(filename);
            Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);

            Student student = currentStudent();
            student.setResumeUrl("/uploads/resumes/" + filename);
            return DtoMapper.student(studentRepository.save(student));
        } catch (IOException ex) {
            throw new BadRequestException("Could not upload resume");
        }
    }

    public List<ApplicationResponse> dashboard() {
        return applicationRepository.findByStudentOrderByAppliedDateDesc(currentStudent())
            .stream()
            .map(DtoMapper::application)
            .toList();
    }

    Student currentStudent() {
        return studentRepository.findByUser(currentUserService.currentUser())
            .orElseThrow(() -> new ResourceNotFoundException("Student profile not found"));
    }
}
