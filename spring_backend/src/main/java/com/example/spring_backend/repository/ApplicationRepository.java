package com.example.spring_backend.repository;

import com.example.spring_backend.model.Application;
import com.example.spring_backend.model.Company;
import com.example.spring_backend.model.Internship;
import com.example.spring_backend.model.Student;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ApplicationRepository extends JpaRepository<Application, Long> {
    boolean existsByStudentAndInternship(Student student, Internship internship);

    Optional<Application> findByStudentAndInternship(Student student, Internship internship);

    List<Application> findByStudentOrderByAppliedDateDesc(Student student);

    List<Application> findByInternshipCompanyOrderByAppliedDateDesc(Company company);
}
