package com.example.spring_backend.controller;

import com.example.spring_backend.dto.AuthDtos.ApplicationResponse;
import com.example.spring_backend.dto.AuthDtos.StudentProfileRequest;
import com.example.spring_backend.dto.AuthDtos.StudentProfileResponse;
import com.example.spring_backend.service.StudentService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/student")
@RequiredArgsConstructor
public class StudentController {
    private final StudentService studentService;

    @GetMapping("/profile")
    public StudentProfileResponse profile() {
        return studentService.profile();
    }

    @PutMapping("/profile")
    public StudentProfileResponse updateProfile(@Valid @org.springframework.web.bind.annotation.RequestBody StudentProfileRequest request) {
        return studentService.update(request);
    }

    @PostMapping("/upload-resume")
    public StudentProfileResponse uploadResume(@RequestParam("file") MultipartFile file) {
        return studentService.uploadResume(file);
    }

    @GetMapping("/dashboard")
    public List<ApplicationResponse> dashboard() {
        return studentService.dashboard();
    }
}
