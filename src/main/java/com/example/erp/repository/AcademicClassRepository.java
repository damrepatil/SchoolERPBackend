package com.example.erp.repository;

import com.example.erp.model.AcademicClass;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.List;

@Repository
public interface AcademicClassRepository extends JpaRepository<AcademicClass, Long> {
    Optional<AcademicClass> findByName(String name);
    List<AcademicClass> findByGrade(String grade);
    List<AcademicClass> findByGradeAndSection(String grade, String section);
}




