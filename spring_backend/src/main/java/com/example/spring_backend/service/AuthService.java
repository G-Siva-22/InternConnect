package com.example.spring_backend.service;

import com.example.spring_backend.dto.AuthDtos.AuthResponse;
import com.example.spring_backend.dto.AuthDtos.CompanyRegisterRequest;
import com.example.spring_backend.dto.AuthDtos.LoginRequest;
import com.example.spring_backend.dto.AuthDtos.RegistrationResponse;
import com.example.spring_backend.dto.AuthDtos.StudentRegisterRequest;
import com.example.spring_backend.exception.BadRequestException;
import com.example.spring_backend.model.AppUser;
import com.example.spring_backend.model.Company;
import com.example.spring_backend.model.Role;
import com.example.spring_backend.model.Student;
import com.example.spring_backend.repository.AppUserRepository;
import com.example.spring_backend.repository.CompanyRepository;
import com.example.spring_backend.repository.StudentRepository;
import com.example.spring_backend.security.AppUserDetailsService;
import com.example.spring_backend.security.JwtService;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final AppUserRepository appUserRepository;
    private final StudentRepository studentRepository;
    private final CompanyRepository companyRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final AppUserDetailsService userDetailsService;
    private final JwtService jwtService;

    @Transactional
    public RegistrationResponse registerStudent(StudentRegisterRequest request) {
        ensureEmailAvailable(request.email());
        AppUser user = appUserRepository.save(AppUser.builder()
            .name(request.name())
            .email(request.email())
            .password(passwordEncoder.encode(request.password()))
            .role(Role.STUDENT)
            .build());

        studentRepository.save(Student.builder()
            .user(user)
            .phone(request.phone())
            .college(request.college())
            .department(request.department())
            .build());

        return registrationResponse(user);
    }

    @Transactional
    public RegistrationResponse registerCompany(CompanyRegisterRequest request) {
        ensureEmailAvailable(request.email());
        AppUser user = appUserRepository.save(AppUser.builder()
            .name(request.companyName())
            .email(request.email())
            .password(passwordEncoder.encode(request.password()))
            .role(Role.COMPANY)
            .build());

        companyRepository.save(Company.builder()
            .user(user)
            .companyName(request.companyName())
            .location(request.location())
            .website(request.website())
            .description(request.description())
            .build());

        return registrationResponse(user);
    }

    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(request.email(), request.password()));
        AppUser user = appUserRepository.findByEmail(request.email())
            .orElseThrow(() -> new BadRequestException("Invalid email or password"));
        return tokenResponse(user);
    }

    private void ensureEmailAvailable(String email) {
        if (appUserRepository.existsByEmail(email)) {
            throw new BadRequestException("Email already registered");
        }
    }

    private AuthResponse tokenResponse(AppUser user) {
        var userDetails = userDetailsService.loadUserByUsername(user.getEmail());
        String token = jwtService.generateToken(userDetails, Map.of("role", user.getRole().name(), "userId", user.getId()));
        return new AuthResponse(token, user.getId(), user.getName(), user.getEmail(), user.getRole());
    }

    private RegistrationResponse registrationResponse(AppUser user) {
        return new RegistrationResponse(
            user.getId(),
            user.getName(),
            user.getEmail(),
            user.getRole(),
            "Account created successfully. Please login to continue.",
            true
        );
    }
}
