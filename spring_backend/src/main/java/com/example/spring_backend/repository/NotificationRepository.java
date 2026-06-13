package com.example.spring_backend.repository;

import com.example.spring_backend.model.AppUser;
import com.example.spring_backend.model.Notification;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NotificationRepository extends JpaRepository<Notification, Long> {
    List<Notification> findByUserOrderByCreatedAtDesc(AppUser user);

    boolean existsByUserAndMessage(AppUser user, String message);
}
