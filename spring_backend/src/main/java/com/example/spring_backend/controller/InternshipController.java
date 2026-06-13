package com.example.spring_backend.controller;

import com.example.spring_backend.dto.AuthDtos.InternshipResponse;
import com.example.spring_backend.service.InternshipService;
import java.math.BigDecimal;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/internships")
@RequiredArgsConstructor
public class InternshipController {
    private final InternshipService internshipService;

    @GetMapping
    public List<InternshipResponse> search(
        @RequestParam(required = false) String location,
        @RequestParam(required = false) String industryType,
        @RequestParam(required = false) String duration,
        @RequestParam(required = false) BigDecimal minStipend
    ) {
        return internshipService.search(location, industryType, duration, minStipend);
    }

    @GetMapping("/{id}")
    public InternshipResponse details(@PathVariable Long id) {
        return internshipService.details(id);
    }
}
