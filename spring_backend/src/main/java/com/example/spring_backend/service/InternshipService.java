package com.example.spring_backend.service;

import com.example.spring_backend.dto.AuthDtos.InternshipResponse;
import com.example.spring_backend.exception.ResourceNotFoundException;
import com.example.spring_backend.repository.InternshipRepository;
import java.math.BigDecimal;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class InternshipService {
    private final InternshipRepository internshipRepository;

    public List<InternshipResponse> search(String location, String industryType, String duration, BigDecimal minStipend) {
        return internshipRepository.search(blankToNull(location), blankToNull(industryType), blankToNull(duration), minStipend)
            .stream()
            .map(DtoMapper::internship)
            .toList();
    }

    public InternshipResponse details(Long id) {
        return internshipRepository.findById(id)
            .filter(internship -> internship.isActive())
            .map(DtoMapper::internship)
            .orElseThrow(() -> new ResourceNotFoundException("Internship not found"));
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value;
    }
}
