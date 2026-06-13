package com.example.spring_backend.repository;

import com.example.spring_backend.model.AppUser;
import com.example.spring_backend.model.Company;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CompanyRepository extends JpaRepository<Company, Long> {
    Optional<Company> findByUser(AppUser user);
}
