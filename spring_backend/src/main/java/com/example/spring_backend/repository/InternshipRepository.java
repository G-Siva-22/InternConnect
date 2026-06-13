package com.example.spring_backend.repository;

import com.example.spring_backend.model.Company;
import com.example.spring_backend.model.Internship;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface InternshipRepository extends JpaRepository<Internship, Long> {
    List<Internship> findByCompanyOrderByCreatedAtDesc(Company company);

    boolean existsByCompanyAndTitle(Company company, String title);

    Optional<Internship> findByCompanyAndTitle(Company company, String title);

    @Query("""
        select i from Internship i
        where i.active = true
        and (:location is null or lower(i.location) like lower(concat('%', :location, '%')))
        and (:industryType is null or lower(i.industryType) like lower(concat('%', :industryType, '%')))
        and (:duration is null or lower(i.duration) like lower(concat('%', :duration, '%')))
        and (:minStipend is null or i.stipend >= :minStipend)
        order by i.createdAt desc
        """)
    List<Internship> search(
        @Param("location") String location,
        @Param("industryType") String industryType,
        @Param("duration") String duration,
        @Param("minStipend") BigDecimal minStipend
    );
}
