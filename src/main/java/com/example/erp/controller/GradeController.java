package com.example.erp.controller;

import com.example.erp.model.Grade;
import com.example.erp.model.Student;
import com.example.erp.model.Subject;
import com.example.erp.model.AcademicClass;
import com.example.erp.repository.GradeRepository;
import com.example.erp.repository.StudentRepository;
import com.example.erp.repository.SubjectRepository;
import com.example.erp.repository.AcademicClassRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@CrossOrigin(
        origins = {"http://localhost:8080", "http://localhost:5173"},
        allowedHeaders = {"*"},
        methods = {
                RequestMethod.GET,
                RequestMethod.POST,
                RequestMethod.PUT,
                RequestMethod.DELETE,
                RequestMethod.OPTIONS
        },
        allowCredentials = "true"
)
@RestController
@RequestMapping("/api/grades")
public class GradeController {

    private final GradeRepository gradeRepository;
    private final StudentRepository studentRepository;
    private final SubjectRepository subjectRepository;
    private final AcademicClassRepository academicClassRepository;

    @Autowired
    public GradeController(
            GradeRepository gradeRepository,
            StudentRepository studentRepository,
            SubjectRepository subjectRepository,
            AcademicClassRepository academicClassRepository) {
        this.gradeRepository = gradeRepository;
        this.studentRepository = studentRepository;
        this.subjectRepository = subjectRepository;
        this.academicClassRepository = academicClassRepository;
    }

    // Get all grades
    @GetMapping
    public ResponseEntity<List<Grade>> getAllGrades() {
        try {
            List<Grade> grades = gradeRepository.findAll();
            return ResponseEntity.ok(grades);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    // Get grade by ID
    @GetMapping("/{id}")
    public ResponseEntity<Grade> getGradeById(@PathVariable Long id) {
        try {
            Optional<Grade> grade = gradeRepository.findById(id);
            return grade.map(ResponseEntity::ok)
                    .orElse(ResponseEntity.notFound().build());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    // Get grades by student
    @GetMapping("/student/{studentId}")
    public ResponseEntity<List<Grade>> getGradesByStudent(@PathVariable Long studentId) {
        try {
            List<Grade> grades = gradeRepository.findByStudentId(studentId);
            return ResponseEntity.ok(grades);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    // Get grades by class
    @GetMapping("/class/{classId}")
    public ResponseEntity<List<Grade>> getGradesByClass(@PathVariable Long classId) {
        try {
            List<Grade> grades = gradeRepository.findByAcademicClassId(classId);
            return ResponseEntity.ok(grades);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    // Get grades by class and subject
    @GetMapping("/class/{classId}/subject/{subjectId}")
    public ResponseEntity<List<Grade>> getGradesByClassAndSubject(
            @PathVariable Long classId,
            @PathVariable Long subjectId) {
        try {
            // Use the method with JOIN FETCH to eagerly load student, subject, and class data
            List<Grade> grades = gradeRepository.findByAcademicClassIdAndSubjectIdWithDetails(classId, subjectId);
            return ResponseEntity.ok(grades);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    // Get grades by student and subject
    @GetMapping("/student/{studentId}/subject/{subjectId}")
    public ResponseEntity<List<Grade>> getGradesByStudentAndSubject(
            @PathVariable Long studentId,
            @PathVariable Long subjectId) {
        try {
            List<Grade> grades = gradeRepository.findByStudentIdAndSubjectId(studentId, subjectId);
            return ResponseEntity.ok(grades);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    // Get average grade for student in subject
    @GetMapping("/student/{studentId}/subject/{subjectId}/average")
    public ResponseEntity<Double> getAverageGrade(
            @PathVariable Long studentId,
            @PathVariable Long subjectId) {
        try {
            Double average = gradeRepository.calculateAverageGrade(studentId, subjectId);
            return ResponseEntity.ok(average != null ? average : 0.0);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    // Create grade
    @PostMapping
    public ResponseEntity<?> createGrade(@RequestBody Grade grade) {
        try {
            // Validate required fields
            if (grade.getStudent() == null || grade.getStudent().getId() == null) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body("{\"error\":\"Student is required\"}");
            }
            if (grade.getSubject() == null || grade.getSubject().getId() == null) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body("{\"error\":\"Subject is required\"}");
            }
            if (grade.getAcademicClass() == null || grade.getAcademicClass().getId() == null) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body("{\"error\":\"Academic class is required\"}");
            }
            if (grade.getMarksObtained() == null || grade.getMaxMarks() == null) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body("{\"error\":\"Marks are required\"}");
            }
            if (grade.getAssessmentType() == null || grade.getAssessmentType().trim().isEmpty()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body("{\"error\":\"Assessment type is required\"}");
            }
            if (grade.getAssessmentName() == null || grade.getAssessmentName().trim().isEmpty()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body("{\"error\":\"Assessment name is required\"}");
            }

            // Load entities from database
            Optional<Student> studentOpt = studentRepository.findById(grade.getStudent().getId());
            if (studentOpt.isEmpty()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body("{\"error\":\"Student not found with id: " + grade.getStudent().getId() + "\"}");
            }

            Optional<Subject> subjectOpt = subjectRepository.findById(grade.getSubject().getId());
            if (subjectOpt.isEmpty()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body("{\"error\":\"Subject not found with id: " + grade.getSubject().getId() + "\"}");
            }

            Optional<AcademicClass> classOpt = academicClassRepository.findById(grade.getAcademicClass().getId());
            if (classOpt.isEmpty()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body("{\"error\":\"Academic class not found with id: " + grade.getAcademicClass().getId() + "\"}");
            }

            // Set loaded entities
            grade.setStudent(studentOpt.get());
            grade.setSubject(subjectOpt.get());
            grade.setAcademicClass(classOpt.get());

            // Set timestamps
            grade.setCreatedAt(java.time.LocalDateTime.now());
            grade.setUpdatedAt(java.time.LocalDateTime.now());

            Grade saved = gradeRepository.save(grade);
            return ResponseEntity.status(HttpStatus.CREATED).body(saved);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("{\"error\":\"Error creating grade: " + e.getMessage() + "\"}");
        }
    }

    // Update grade
    @PutMapping("/{id}")
    public ResponseEntity<?> updateGrade(@PathVariable Long id, @RequestBody Grade grade) {
        try {
            Optional<Grade> existingOpt = gradeRepository.findById(id);
            if (existingOpt.isEmpty()) {
                return ResponseEntity.notFound().build();
            }

            Grade existing = existingOpt.get();

            // Update fields
            if (grade.getMarksObtained() != null) {
                existing.setMarksObtained(grade.getMarksObtained());
            }
            if (grade.getMaxMarks() != null) {
                existing.setMaxMarks(grade.getMaxMarks());
            }
            if (grade.getAssessmentType() != null) {
                existing.setAssessmentType(grade.getAssessmentType());
            }
            if (grade.getAssessmentName() != null) {
                existing.setAssessmentName(grade.getAssessmentName());
            }
            if (grade.getWeightage() != null) {
                existing.setWeightage(grade.getWeightage());
            }
            if (grade.getAssessmentDate() != null) {
                existing.setAssessmentDate(grade.getAssessmentDate());
            }
            if (grade.getDueDate() != null) {
                existing.setDueDate(grade.getDueDate());
            }
            if (grade.getRemarks() != null) {
                existing.setRemarks(grade.getRemarks());
            }
            if (grade.getTerm() != null) {
                existing.setTerm(grade.getTerm());
            }
            if (grade.getAcademicYear() != null) {
                existing.setAcademicYear(grade.getAcademicYear());
            }

            existing.setUpdatedAt(java.time.LocalDateTime.now());

            Grade saved = gradeRepository.save(existing);
            return ResponseEntity.ok(saved);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error updating grade: " + e.getMessage());
        }
    }

    // Delete grade
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteGrade(@PathVariable Long id) {
        try {
            if (!gradeRepository.existsById(id)) {
                return ResponseEntity.notFound().build();
            }
            gradeRepository.deleteById(id);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error deleting grade: " + e.getMessage());
        }
    }

    // Bulk create grades (for entering multiple grades at once)
    @PostMapping("/bulk")
    public ResponseEntity<?> createBulkGrades(@RequestBody List<Grade> grades) {
        try {
            if (grades == null || grades.isEmpty()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body("{\"error\":\"No grades provided\"}");
            }

            List<Grade> savedGrades = new java.util.ArrayList<>();
            List<String> errors = new java.util.ArrayList<>();
            
            for (int i = 0; i < grades.size(); i++) {
                Grade grade = grades.get(i);
                
                // Validate required fields
                if (grade.getStudent() == null || grade.getStudent().getId() == null) {
                    errors.add("Grade " + (i + 1) + ": Student is required");
                    continue;
                }
                if (grade.getSubject() == null || grade.getSubject().getId() == null) {
                    errors.add("Grade " + (i + 1) + ": Subject is required");
                    continue;
                }
                if (grade.getAcademicClass() == null || grade.getAcademicClass().getId() == null) {
                    errors.add("Grade " + (i + 1) + ": Academic class is required");
                    continue;
                }
                if (grade.getMarksObtained() == null || grade.getMaxMarks() == null) {
                    errors.add("Grade " + (i + 1) + ": Marks are required");
                    continue;
                }
                if (grade.getAssessmentType() == null || grade.getAssessmentType().trim().isEmpty()) {
                    errors.add("Grade " + (i + 1) + ": Assessment type is required");
                    continue;
                }
                if (grade.getAssessmentName() == null || grade.getAssessmentName().trim().isEmpty()) {
                    errors.add("Grade " + (i + 1) + ": Assessment name is required");
                    continue;
                }

                Optional<Student> studentOpt = studentRepository.findById(grade.getStudent().getId());
                Optional<Subject> subjectOpt = subjectRepository.findById(grade.getSubject().getId());
                Optional<AcademicClass> classOpt = academicClassRepository.findById(grade.getAcademicClass().getId());

                if (studentOpt.isEmpty()) {
                    errors.add("Grade " + (i + 1) + ": Student not found");
                    continue;
                }
                if (subjectOpt.isEmpty()) {
                    errors.add("Grade " + (i + 1) + ": Subject not found");
                    continue;
                }
                if (classOpt.isEmpty()) {
                    errors.add("Grade " + (i + 1) + ": Academic class not found");
                    continue;
                }

                try {
                    grade.setStudent(studentOpt.get());
                    grade.setSubject(subjectOpt.get());
                    grade.setAcademicClass(classOpt.get());
                    grade.setCreatedAt(java.time.LocalDateTime.now());
                    grade.setUpdatedAt(java.time.LocalDateTime.now());
                    savedGrades.add(gradeRepository.save(grade));
                } catch (Exception e) {
                    errors.add("Grade " + (i + 1) + ": " + e.getMessage());
                }
            }
            
            if (savedGrades.isEmpty() && !errors.isEmpty()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body("{\"error\":\"" + String.join("; ", errors) + "\"}");
            }
            
            return ResponseEntity.status(HttpStatus.CREATED).body(savedGrades);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("{\"error\":\"Error creating bulk grades: " + e.getMessage() + "\"}");
        }
    }
}

