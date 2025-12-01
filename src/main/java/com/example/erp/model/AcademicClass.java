package com.example.erp.model;

import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

@Entity
@Table(name = "academic_classes")
public class AcademicClass {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, unique = true)
    private String name;
    
    @Column
    private String grade;
    
    @Column
    private String section;
    
    @Column
    private String room;
    
    @Column(name = "class_teacher")
    private String classTeacher;
    
    @Column(name = "student_count")
    private Integer studentCount;
    
    @Column(length = 2000)
    private String description;
    
    @OneToMany(mappedBy = "academicClass", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @JsonManagedReference
    private List<TimetableEntry> timetableEntries;
    
    @OneToMany(mappedBy = "academicClass", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @JsonIgnoreProperties({"academicClass"})
    private List<Syllabus> syllabi;
    
    public AcademicClass() {}
    
    // Getters and setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public String getGrade() {
        return grade;
    }
    
    public void setGrade(String grade) {
        this.grade = grade;
    }
    
    public String getSection() {
        return section;
    }
    
    public void setSection(String section) {
        this.section = section;
    }
    
    public String getRoom() {
        return room;
    }
    
    public void setRoom(String room) {
        this.room = room;
    }
    
    public String getClassTeacher() {
        return classTeacher;
    }
    
    public void setClassTeacher(String classTeacher) {
        this.classTeacher = classTeacher;
    }
    
    public Integer getStudentCount() {
        return studentCount;
    }
    
    public void setStudentCount(Integer studentCount) {
        this.studentCount = studentCount;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public List<TimetableEntry> getTimetableEntries() {
        return timetableEntries;
    }
    
    public void setTimetableEntries(List<TimetableEntry> timetableEntries) {
        this.timetableEntries = timetableEntries;
    }
    
    public List<Syllabus> getSyllabi() {
        return syllabi;
    }
    
    public void setSyllabi(List<Syllabus> syllabi) {
        this.syllabi = syllabi;
    }
}


