package com.example.erp.repository;

import com.example.erp.model.Subject;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SubjectRepository extends JpaRepository<Subject, Long> {
    Optional<Subject> findByName(String name);
    Optional<Subject> findByCode(String code);
    List<Subject> findByIsActiveTrue();
    List<Subject> findByCategory(String category);
}




