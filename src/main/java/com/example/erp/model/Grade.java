package com.example.erp.model;

import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "grades")
public class Grade {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private Student student;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "subject_id", nullable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private Subject subject;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "class_id", nullable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "timetableEntries"})
    private AcademicClass academicClass;
    
    @Column(nullable = false)
    private String assessmentType; // "Exam", "Quiz", "Assignment", "Project", "Midterm", "Final", "Homework"
    
    @Column(nullable = false)
    private String assessmentName; // e.g., "Unit Test 1", "Final Exam", "Project Presentation"
    
    @Column(nullable = false)
    private Double marksObtained;
    
    @Column(nullable = false)
    private Double maxMarks;
    
    @Column
    private Double percentage; // Calculated: (marksObtained / maxMarks) * 100
    
    @Column
    private String letterGrade; // "A+", "A", "B+", "B", "C+", "C", "D", "F"
    
    @Column
    private Double weightage; // Weight of this assessment in final grade (e.g., 0.3 for 30%)
    
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Column(name = "assessment_date")
    private LocalDate assessmentDate;
    
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Column(name = "due_date")
    private LocalDate dueDate;
    
    @Column(length = 1000)
    private String remarks;
    
    @Column(name = "term")
    private String term; // "Term 1", "Term 2", "Term 3", "Semester 1", "Semester 2", "Annual"
    
    @Column(name = "academic_year")
    private String academicYear; // e.g., "2024-2025"
    
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now();
    
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    @Column(name = "updated_at")
    private LocalDateTime updatedAt = LocalDateTime.now();
    
    public Grade() {}
    
    // Auto-calculate percentage and letter grade
    @PrePersist
    @PreUpdate
    private void calculateGrade() {
        if (marksObtained != null && maxMarks != null && maxMarks > 0) {
            this.percentage = (marksObtained / maxMarks) * 100;
            this.letterGrade = calculateLetterGrade(this.percentage);
        }
        this.updatedAt = LocalDateTime.now();
    }
    
    private String calculateLetterGrade(Double percentage) {
        if (percentage >= 97) return "A+";
        if (percentage >= 93) return "A";
        if (percentage >= 90) return "A-";
        if (percentage >= 87) return "B+";
        if (percentage >= 83) return "B";
        if (percentage >= 80) return "B-";
        if (percentage >= 77) return "C+";
        if (percentage >= 73) return "C";
        if (percentage >= 70) return "C-";
        if (percentage >= 67) return "D+";
        if (percentage >= 63) return "D";
        if (percentage >= 60) return "D-";
        return "F";
    }
    
    // Getters and setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public Student getStudent() {
        return student;
    }
    
    public void setStudent(Student student) {
        this.student = student;
    }
    
    public Subject getSubject() {
        return subject;
    }
    
    public void setSubject(Subject subject) {
        this.subject = subject;
    }
    
    public AcademicClass getAcademicClass() {
        return academicClass;
    }
    
    public void setAcademicClass(AcademicClass academicClass) {
        this.academicClass = academicClass;
    }
    
    public String getAssessmentType() {
        return assessmentType;
    }
    
    public void setAssessmentType(String assessmentType) {
        this.assessmentType = assessmentType;
    }
    
    public String getAssessmentName() {
        return assessmentName;
    }
    
    public void setAssessmentName(String assessmentName) {
        this.assessmentName = assessmentName;
    }
    
    public Double getMarksObtained() {
        return marksObtained;
    }
    
    public void setMarksObtained(Double marksObtained) {
        this.marksObtained = marksObtained;
    }
    
    public Double getMaxMarks() {
        return maxMarks;
    }
    
    public void setMaxMarks(Double maxMarks) {
        this.maxMarks = maxMarks;
    }
    
    public Double getPercentage() {
        return percentage;
    }
    
    public void setPercentage(Double percentage) {
        this.percentage = percentage;
    }
    
    public String getLetterGrade() {
        return letterGrade;
    }
    
    public void setLetterGrade(String letterGrade) {
        this.letterGrade = letterGrade;
    }
    
    public Double getWeightage() {
        return weightage;
    }
    
    public void setWeightage(Double weightage) {
        this.weightage = weightage;
    }
    
    public LocalDate getAssessmentDate() {
        return assessmentDate;
    }
    
    public void setAssessmentDate(LocalDate assessmentDate) {
        this.assessmentDate = assessmentDate;
    }
    
    public LocalDate getDueDate() {
        return dueDate;
    }
    
    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }
    
    public String getRemarks() {
        return remarks;
    }
    
    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }
    
    public String getTerm() {
        return term;
    }
    
    public void setTerm(String term) {
        this.term = term;
    }
    
    public String getAcademicYear() {
        return academicYear;
    }
    
    public void setAcademicYear(String academicYear) {
        this.academicYear = academicYear;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
    
    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
    
    // Helper methods
    @JsonProperty("studentName")
    public String getStudentName() {
        if (student != null) {
            return student.getFirstName() + " " + student.getLastName();
        }
        return null;
    }
    
    @JsonProperty("subjectName")
    public String getSubjectName() {
        return subject != null ? subject.getName() : null;
    }
    
    @JsonProperty("className")
    public String getClassName() {
        return academicClass != null ? academicClass.getName() : null;
    }
}

