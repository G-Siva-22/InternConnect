package com.example.spring_backend.service;

import com.example.spring_backend.dto.AuthDtos.MessageRequest;
import com.example.spring_backend.dto.AuthDtos.MessageResponse;
import com.example.spring_backend.exception.ResourceNotFoundException;
import com.example.spring_backend.model.Message;
import com.example.spring_backend.repository.AppUserRepository;
import com.example.spring_backend.repository.MessageRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class MessageService {
    private final CurrentUserService currentUserService;
    private final AppUserRepository appUserRepository;
    private final MessageRepository messageRepository;
    private final NotificationService notificationService;

    @Transactional
    public MessageResponse send(MessageRequest request) {
        var sender = currentUserService.currentUser();
        var receiver = appUserRepository.findById(request.receiverId())
            .orElseThrow(() -> new ResourceNotFoundException("Receiver not found"));

        Message message = messageRepository.save(Message.builder()
            .sender(sender)
            .receiver(receiver)
            .content(request.content())
            .build());

        notificationService.notify(receiver, "New message from " + sender.getName());
        return DtoMapper.message(message);
    }

    public List<MessageResponse> conversation(Long userId) {
        var current = currentUserService.currentUser();
        var other = appUserRepository.findById(userId)
            .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return messageRepository.findConversation(current, other)
            .stream()
            .map(DtoMapper::message)
            .toList();
    }
}
