package com.example.erp.controller;

import com.example.erp.model.Student;
import com.example.erp.repository.StudentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@CrossOrigin(origins = "http://localhost:8080") // Updated to match frontend port
@RestController
@RequestMapping("/api/students")
public class StudentController {

    private final StudentRepository studentRepository;

    @Autowired
    public StudentController(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    @PostMapping
    public ResponseEntity<?> addStudent(@RequestBody Student student) {
        try {
            // Basic validation
            if (student.getFirstName() == null || student.getFirstName().trim().isEmpty()) {
                return ResponseEntity.badRequest().body("First name is required");
            }
            if (student.getLastName() == null || student.getLastName().trim().isEmpty()) {
                return ResponseEntity.badRequest().body("Last name is required");
            }
            if (student.getParentName() == null || student.getParentName().trim().isEmpty()) {
                return ResponseEntity.badRequest().body("Parent name is required");
            }
            if (student.getParentPhone() == null || student.getParentPhone().trim().isEmpty()) {
                return ResponseEntity.badRequest().body("Parent phone is required");
            }

            Student savedStudent = studentRepository.save(student);
            return ResponseEntity.status(HttpStatus.CREATED).body(savedStudent);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error creating student: " + e.getMessage());
        }
    }

    @GetMapping
    public ResponseEntity<List<Student>> getAllStudents() {
        try {
            List<Student> students = studentRepository.findAll();
            return ResponseEntity.ok(students);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<Student> getStudentById(@PathVariable Long id) {
        try {
            Optional<Student> student = studentRepository.findById(id);
            return student.map(ResponseEntity::ok)
                    .orElse(ResponseEntity.notFound().build());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateStudent(@PathVariable Long id, @RequestBody Student student) {
        try {
            if (!studentRepository.existsById(id)) {
                return ResponseEntity.notFound().build();
            }
            student.setId(id);
            Student updatedStudent = studentRepository.save(student);
            return ResponseEntity.ok(updatedStudent);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error updating student: " + e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteStudent(@PathVariable Long id) {
        try {
            if (!studentRepository.existsById(id)) {
                return ResponseEntity.notFound().build();
            }
            studentRepository.deleteById(id);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error deleting student: " + e.getMessage());
        }
    }

    @GetMapping("/search")
    public ResponseEntity<List<Student>> searchStudents(@RequestParam String query) {
        try {
            // This is a simple search - you might want to implement more sophisticated search
            List<Student> students = studentRepository.findAll().stream()
                    .filter(student -> 
                        student.getFirstName().toLowerCase().contains(query.toLowerCase()) ||
                        student.getLastName().toLowerCase().contains(query.toLowerCase()) ||
                        (student.getEmail() != null && student.getEmail().toLowerCase().contains(query.toLowerCase()))
                    )
                    .toList();
            return ResponseEntity.ok(students);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PostMapping("/assign-barcodes")
    public ResponseEntity<?> assignBarcodesToExistingStudents() {
        try {
            List<Student> students = studentRepository.findAll();
            int counter = 1;
            
            for (Student student : students) {
                if (student.getBarcode() == null || student.getBarcode().isEmpty()) {
                    // Generate a more robust barcode format: AC-YYYY-NNNN
                    // AC = Academe Connect, YYYY = Year, NNNN = Sequential number
                    String year = String.valueOf(java.time.Year.now().getValue());
                    String barcode = "AC-" + year + "-" + String.format("%04d", counter);
                    student.setBarcode(barcode);
                    studentRepository.save(student);
                    counter++;
                }
            }
            
            return ResponseEntity.ok("Barcodes assigned to " + (counter - 1) + " students");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error assigning barcodes: " + e.getMessage());
        }
    }
    
    @PostMapping("/regenerate-barcodes")
    public ResponseEntity<?> regenerateAllBarcodes() {
        try {
            List<Student> students = studentRepository.findAll();
            int counter = 1;
            
            for (Student student : students) {
                // Generate a more robust barcode format: AC-YYYY-NNNN
                String year = String.valueOf(java.time.Year.now().getValue());
                String barcode = "AC-" + year + "-" + String.format("%04d", counter);
                student.setBarcode(barcode);
                studentRepository.save(student);
                counter++;
            }
            
            return ResponseEntity.ok("All barcodes regenerated for " + students.size() + " students");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error regenerating barcodes: " + e.getMessage());
        }
    }
    
    @GetMapping("/barcode/{barcode}")
    public ResponseEntity<?> getStudentByBarcode(@PathVariable String barcode) {
        try {
            String cleanBarcode = barcode.trim().toUpperCase();
            Optional<Student> student = studentRepository.findByBarcodeExact(cleanBarcode);
            
            if (student.isPresent()) {
                return ResponseEntity.ok(student.get());
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error finding student: " + e.getMessage());
        }
    }
}
