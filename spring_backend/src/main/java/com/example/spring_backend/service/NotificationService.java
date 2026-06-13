package com.example.spring_backend.service;

import com.example.spring_backend.dto.AuthDtos.NotificationResponse;
import com.example.spring_backend.exception.ResourceNotFoundException;
import com.example.spring_backend.model.AppUser;
import com.example.spring_backend.model.Notification;
import com.example.spring_backend.repository.NotificationRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class NotificationService {
    private final NotificationRepository notificationRepository;
    private final CurrentUserService currentUserService;

    public void notify(AppUser user, String message) {
        notificationRepository.save(Notification.builder().user(user).message(message).build());
    }

    public List<NotificationResponse> mine() {
        return notificationRepository.findByUserOrderByCreatedAtDesc(currentUserService.currentUser())
            .stream()
            .map(DtoMapper::notification)
            .toList();
    }

    public NotificationResponse markRead(Long notificationId) {
        var notification = notificationRepository.findById(notificationId)
            .orElseThrow(() -> new ResourceNotFoundException("Notification not found"));
        if (!notification.getUser().getId().equals(currentUserService.currentUser().getId())) {
            throw new ResourceNotFoundException("Notification not found");
        }
        notification.setRead(true);
        return DtoMapper.notification(notificationRepository.save(notification));
    }
}
