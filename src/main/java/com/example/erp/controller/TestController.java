package com.example.erp.controller;

import com.example.erp.repository.StudentRepository;
import com.example.erp.repository.StaffRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/test")
@CrossOrigin(origins = "http://localhost:8080")
public class TestController {

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private StaffRepository staffRepository;

    @GetMapping("/health")
    public String health() {
        return "Backend is running!";
    }

    @GetMapping("/hello")
    public String hello() {
        return "Hello from ERP Backend!";
    }

    @GetMapping("/db-status")
    public String dbStatus() {
        try {
            long studentCount = studentRepository.count();
            return "Database connected! Total students: " + studentCount;
        } catch (Exception e) {
            return "Database error: " + e.getMessage();
        }
    }

    @GetMapping("/students-count")
    public String studentsCount() {
        try {
            long count = studentRepository.count();
            return "Total students in database: " + count;
        } catch (Exception e) {
            return "Error counting students: " + e.getMessage();
        }
    }

    @GetMapping("/staff-count")
    public String staffCount() {
        try {
            long count = staffRepository.count();
            return "Total staff in database: " + count;
        } catch (Exception e) {
            return "Error counting staff: " + e.getMessage();
        }
    }

    @GetMapping("/db-test")
    public String dbTest() {
        try {
            // Test if we can connect to the database
            studentRepository.count();
            return "Database connection: SUCCESS";
        } catch (Exception e) {
            return "Database connection: FAILED - " + e.getMessage();
        }
    }
}
