package com.example.spring_backend.repository;

import com.example.spring_backend.model.Application;
import com.example.spring_backend.model.Interview;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InterviewRepository extends JpaRepository<Interview, Long> {
    Optional<Interview> findByApplication(Application application);
}
