package com.example.erp.repository;

import com.example.erp.model.Grade;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface GradeRepository extends JpaRepository<Grade, Long> {
    
    // Find grades by student
    List<Grade> findByStudentId(Long studentId);
    
    // Find grades by subject
    List<Grade> findBySubjectId(Long subjectId);
    
    // Find grades by class
    List<Grade> findByAcademicClassId(Long classId);
    
    // Find grades by student and subject
    List<Grade> findByStudentIdAndSubjectId(Long studentId, Long subjectId);
    
    // Find grades by class and subject
    List<Grade> findByAcademicClassIdAndSubjectId(Long classId, Long subjectId);
    
    // Find grades by class and subject with eager loading
    @Query("SELECT g FROM Grade g JOIN FETCH g.student JOIN FETCH g.subject JOIN FETCH g.academicClass WHERE g.academicClass.id = :classId AND g.subject.id = :subjectId")
    List<Grade> findByAcademicClassIdAndSubjectIdWithDetails(@Param("classId") Long classId, @Param("subjectId") Long subjectId);
    
    // Find grades by student, subject, and term
    List<Grade> findByStudentIdAndSubjectIdAndTerm(Long studentId, Long subjectId, String term);
    
    // Find grades by assessment type
    List<Grade> findByAssessmentType(String assessmentType);
    
    // Find grades by class, subject, and assessment type
    List<Grade> findByAcademicClassIdAndSubjectIdAndAssessmentType(Long classId, Long subjectId, String assessmentType);
    
    // Calculate average grade for a student in a subject
    @Query("SELECT AVG(g.percentage) FROM Grade g WHERE g.student.id = :studentId AND g.subject.id = :subjectId")
    Double calculateAverageGrade(@Param("studentId") Long studentId, @Param("subjectId") Long subjectId);
    
    // Calculate weighted average grade for a student in a subject
    @Query("SELECT SUM(g.percentage * COALESCE(g.weightage, 1.0)) / SUM(COALESCE(g.weightage, 1.0)) FROM Grade g WHERE g.student.id = :studentId AND g.subject.id = :subjectId")
    Double calculateWeightedAverageGrade(@Param("studentId") Long studentId, @Param("subjectId") Long subjectId);
}

