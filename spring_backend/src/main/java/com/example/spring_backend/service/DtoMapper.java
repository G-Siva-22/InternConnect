package com.example.spring_backend.service;

import com.example.spring_backend.dto.AuthDtos.AnalyticsResponse;
import com.example.spring_backend.dto.AuthDtos.ApplicationResponse;
import com.example.spring_backend.dto.AuthDtos.CompanyProfileResponse;
import com.example.spring_backend.dto.AuthDtos.InterviewResponse;
import com.example.spring_backend.dto.AuthDtos.InternshipResponse;
import com.example.spring_backend.dto.AuthDtos.MessageResponse;
import com.example.spring_backend.dto.AuthDtos.NotificationResponse;
import com.example.spring_backend.dto.AuthDtos.StudentProfileResponse;
import com.example.spring_backend.dto.AuthDtos.UserResponse;
import com.example.spring_backend.model.AppUser;
import com.example.spring_backend.model.Application;
import com.example.spring_backend.model.Company;
import com.example.spring_backend.model.Interview;
import com.example.spring_backend.model.Internship;
import com.example.spring_backend.model.Message;
import com.example.spring_backend.model.Notification;
import com.example.spring_backend.model.Student;

public final class DtoMapper {
    private DtoMapper() {
    }

    public static UserResponse user(AppUser user) {
        return new UserResponse(user.getId(), user.getName(), user.getEmail(), user.getRole(), user.isActive(), user.getCreatedAt());
    }

    public static StudentProfileResponse student(Student student) {
        AppUser user = student.getUser();
        return new StudentProfileResponse(
            student.getStudentId(),
            user.getId(),
            user.getName(),
            user.getEmail(),
            student.getPhone(),
            student.getCollege(),
            student.getDepartment(),
            student.getSkills(),
            student.getResumeUrl(),
            student.getProfilePhoto()
        );
    }

    public static CompanyProfileResponse company(Company company) {
        AppUser user = company.getUser();
        return new CompanyProfileResponse(
            company.getCompanyId(),
            user.getId(),
            company.getCompanyName(),
            user.getEmail(),
            company.getLocation(),
            company.getWebsite(),
            company.getDescription()
        );
    }

    public static InternshipResponse internship(Internship internship) {
        Company company = internship.getCompany();
        return new InternshipResponse(
            internship.getInternshipId(),
            company.getCompanyId(),
            company.getCompanyName(),
            internship.getTitle(),
            internship.getDescription(),
            internship.getRequirements(),
            internship.getLocation(),
            internship.getIndustryType(),
            internship.getDuration(),
            internship.getStipend(),
            internship.getDeadline(),
            internship.isActive(),
            internship.getCreatedAt()
        );
    }

    public static ApplicationResponse application(Application application) {
        return new ApplicationResponse(
            application.getApplicationId(),
            application.getStudent().getStudentId(),
            application.getStudent().getUser().getName(),
            application.getInternship().getInternshipId(),
            application.getInternship().getTitle(),
            application.getInternship().getCompany().getCompanyName(),
            application.getStatus(),
            application.getCoverLetter(),
            application.getAppliedDate()
        );
    }

    public static NotificationResponse notification(Notification notification) {
        return new NotificationResponse(
            notification.getNotificationId(),
            notification.getMessage(),
            notification.isRead(),
            notification.getCreatedAt()
        );
    }

    public static MessageResponse message(Message message) {
        return new MessageResponse(
            message.getMessageId(),
            message.getSender().getId(),
            message.getSender().getName(),
            message.getReceiver().getId(),
            message.getReceiver().getName(),
            message.getContent(),
            message.getTimestamp()
        );
    }

    public static InterviewResponse interview(Interview interview) {
        return new InterviewResponse(
            interview.getInterviewId(),
            interview.getApplication().getApplicationId(),
            interview.getScheduledAt(),
            interview.getMeetingLink(),
            interview.getNotes()
        );
    }

    public static AnalyticsResponse analytics(long students, long companies, long internships, long applications) {
        return new AnalyticsResponse(students, companies, internships, applications);
    }
}
