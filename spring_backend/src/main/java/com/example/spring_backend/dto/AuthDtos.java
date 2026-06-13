package com.example.spring_backend.dto;

import com.example.spring_backend.model.ApplicationStatus;
import com.example.spring_backend.model.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public final class AuthDtos {
    private AuthDtos() {
    }

    public record StudentRegisterRequest(
        @NotBlank String name,
        @Email @NotBlank String email,
        @NotBlank String password,
        @NotBlank String phone,
        @NotBlank String college,
        @NotBlank String department
    ) {
    }

    public record CompanyRegisterRequest(
        @NotBlank String companyName,
        @Email @NotBlank String email,
        @NotBlank String password,
        @NotBlank String location,
        String website,
        String description
    ) {
    }

    public record LoginRequest(@Email @NotBlank String email, @NotBlank String password) {
    }

    public record AuthResponse(String token, Long userId, String name, String email, Role role) {
    }

    public record RegistrationResponse(
        Long userId,
        String name,
        String email,
        Role role,
        String message,
        boolean loginRequired
    ) {
    }

    public record UserResponse(Long id, String name, String email, Role role, boolean active, LocalDateTime createdAt) {
    }

    public record StudentProfileResponse(
        Long studentId,
        Long userId,
        String name,
        String email,
        String phone,
        String college,
        String department,
        String skills,
        String resumeUrl,
        String profilePhoto
    ) {
    }

    public record StudentProfileRequest(
        @NotBlank String name,
        @NotBlank String phone,
        @NotBlank String college,
        @NotBlank String department,
        String skills,
        String profilePhoto
    ) {
    }

    public record CompanyProfileResponse(
        Long companyId,
        Long userId,
        String companyName,
        String email,
        String location,
        String website,
        String description
    ) {
    }

    public record CompanyProfileRequest(
        @NotBlank String companyName,
        @NotBlank String location,
        String website,
        String description
    ) {
    }

    public record InternshipRequest(
        @NotBlank String title,
        @NotBlank String description,
        @NotBlank String requirements,
        @NotBlank String location,
        @NotBlank String industryType,
        @NotBlank String duration,
        @NotNull @PositiveOrZero BigDecimal stipend,
        @NotNull LocalDate deadline
    ) {
    }

    public record InternshipResponse(
        Long internshipId,
        Long companyId,
        String companyName,
        String title,
        String description,
        String requirements,
        String location,
        String industryType,
        String duration,
        BigDecimal stipend,
        LocalDate deadline,
        boolean active,
        LocalDateTime createdAt
    ) {
    }

    public record ApplyRequest(String coverLetter) {
    }

    public record ApplicationResponse(
        Long applicationId,
        Long studentId,
        String studentName,
        Long internshipId,
        String internshipTitle,
        String companyName,
        ApplicationStatus status,
        String coverLetter,
        LocalDateTime appliedDate
    ) {
    }

    public record StatusUpdateRequest(@NotNull Long applicationId, @NotNull ApplicationStatus status) {
    }

    public record NotificationResponse(Long notificationId, String message, boolean read, LocalDateTime createdAt) {
    }

    public record MessageRequest(@NotNull Long receiverId, @NotBlank String content) {
    }

    public record MessageResponse(
        Long messageId,
        Long senderId,
        String senderName,
        Long receiverId,
        String receiverName,
        String content,
        LocalDateTime timestamp
    ) {
    }

    public record InterviewRequest(
        @NotNull Long applicationId,
        @NotNull LocalDateTime scheduledAt,
        String meetingLink,
        String notes
    ) {
    }

    public record InterviewResponse(
        Long interviewId,
        Long applicationId,
        LocalDateTime scheduledAt,
        String meetingLink,
        String notes
    ) {
    }

    public record AnalyticsResponse(long totalStudents, long totalCompanies, long totalInternships, long totalApplications) {
    }
}
