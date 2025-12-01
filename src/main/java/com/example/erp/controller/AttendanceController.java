package com.example.erp.controller;

import com.example.erp.model.Attendance;
import com.example.erp.model.Student;
import com.example.erp.repository.AttendanceRepository;
import com.example.erp.repository.StudentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/attendance")
@CrossOrigin(origins = {"http://localhost:8080", "http://localhost:5173"})
public class AttendanceController {

    @Autowired
    private AttendanceRepository attendanceRepository;
    
    @Autowired
    private StudentRepository studentRepository;

    @GetMapping
    public ResponseEntity<List<Attendance>> getByDate(
            @RequestParam("date") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date
    ) {
        return ResponseEntity.ok(attendanceRepository.findAllByDate(date));
    }

    @PostMapping("/mark")
    public ResponseEntity<?> mark(
            @RequestParam("studentId") Long studentId,
            @RequestParam("date") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam("status") String status
    ) {
        try {
            // Check if student exists
            if (!studentRepository.existsById(studentId)) {
                return ResponseEntity.badRequest().body("Student not found");
            }

        Attendance attendance = attendanceRepository
                .findByStudentIdAndDate(studentId, date)
                .orElse(new Attendance(studentId, date, status));
            
        attendance.setStatus(status);
            attendance.setMarkedAt(LocalDateTime.now());
            
        return ResponseEntity.ok(attendanceRepository.save(attendance));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error marking attendance: " + e.getMessage());
        }
    }

    @PostMapping("/scan")
    public ResponseEntity<?> scanBarcode(
            @RequestParam("barcode") String barcode,
            @RequestParam(value = "date", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date
    ) {
        try {
            // Use current date if not provided
            if (date == null) {
                date = LocalDate.now();
            }

            // Validate barcode format
            if (barcode == null || barcode.trim().isEmpty()) {
                return ResponseEntity.badRequest().body("Invalid barcode: empty or null");
            }
            
            // Clean and normalize barcode
            String cleanBarcode = barcode.trim().toUpperCase();
            
            // Find student by barcode (exact match only)
            Optional<Student> studentOpt = studentRepository.findByBarcode(cleanBarcode);
            
            if (studentOpt.isEmpty()) {
                return ResponseEntity.badRequest().body("Student not found for barcode: " + cleanBarcode);
            }
            
            Student student = studentOpt.get();
            
            // Check if attendance already exists for today
            Optional<Attendance> existingAttendance = attendanceRepository
                    .findByStudentIdAndDate(student.getId(), date);
            
            if (existingAttendance.isPresent()) {
                Attendance attendance = existingAttendance.get();
                if ("present".equals(attendance.getStatus())) {
                    return ResponseEntity.badRequest().body("Student already marked present for " + date);
                }
            }

            // Mark attendance as present
            Attendance attendance = existingAttendance.orElse(
                    new Attendance(student.getId(), date, "present")
            );
            
            attendance.setStatus("present");
            attendance.setMarkedAt(LocalDateTime.now());
            
            Attendance savedAttendance = attendanceRepository.save(attendance);
            
            // Return success response with student info
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Attendance marked successfully");
            response.put("attendance", savedAttendance);
            response.put("student", Map.of(
                    "id", student.getId(),
                    "name", student.getFirstName() + " " + student.getLastName(),
                    "class", student.getStudentClass(),
                    "section", student.getSection()
            ));
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            e.printStackTrace(); // Print full stack trace for debugging
            String errorMessage = e.getMessage();
            if (errorMessage == null) {
                errorMessage = "Unknown error occurred";
            }
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error processing barcode scan: " + errorMessage);
        }
    }

}


