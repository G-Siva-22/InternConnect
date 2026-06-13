package com.example.spring_backend.controller;

import com.example.spring_backend.dto.AuthDtos.AnalyticsResponse;
import com.example.spring_backend.dto.AuthDtos.UserResponse;
import com.example.spring_backend.service.AdminService;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {
    private final AdminService adminService;

    @GetMapping("/users")
    public List<UserResponse> users() {
        return adminService.users();
    }

    @PutMapping("/user/{id}/block")
    public UserResponse blockUser(@PathVariable Long id) {
        return adminService.blockUser(id);
    }

    @DeleteMapping("/user/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteUser(@PathVariable Long id) {
        adminService.deleteUser(id);
    }

    @GetMapping("/reports")
    public List<Map<String, Object>> reports() {
        return adminService.reports();
    }

    @GetMapping("/analytics")
    public AnalyticsResponse analytics() {
        return adminService.analytics();
    }
}
