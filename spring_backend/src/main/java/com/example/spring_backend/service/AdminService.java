package com.example.spring_backend.service;

import com.example.spring_backend.dto.AuthDtos.AnalyticsResponse;
import com.example.spring_backend.dto.AuthDtos.UserResponse;
import com.example.spring_backend.exception.ResourceNotFoundException;
import com.example.spring_backend.repository.AppUserRepository;
import com.example.spring_backend.repository.ApplicationRepository;
import com.example.spring_backend.repository.CompanyRepository;
import com.example.spring_backend.repository.InternshipRepository;
import com.example.spring_backend.repository.StudentRepository;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AdminService {
    private final AppUserRepository appUserRepository;
    private final StudentRepository studentRepository;
    private final CompanyRepository companyRepository;
    private final InternshipRepository internshipRepository;
    private final ApplicationRepository applicationRepository;

    public List<UserResponse> users() {
        return appUserRepository.findAll()
            .stream()
            .map(DtoMapper::user)
            .toList();
    }

    @Transactional
    public UserResponse blockUser(Long id) {
        var user = appUserRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        user.setActive(false);
        return DtoMapper.user(appUserRepository.save(user));
    }

    @Transactional
    public void deleteUser(Long id) {
        if (!appUserRepository.existsById(id)) {
            throw new ResourceNotFoundException("User not found");
        }
        appUserRepository.deleteById(id);
    }

    public AnalyticsResponse analytics() {
        return DtoMapper.analytics(
            studentRepository.count(),
            companyRepository.count(),
            internshipRepository.count(),
            applicationRepository.count()
        );
    }

    public List<Map<String, Object>> reports() {
        return List.of();
    }
}
