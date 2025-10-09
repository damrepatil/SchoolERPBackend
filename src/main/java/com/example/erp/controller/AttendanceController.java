package com.example.erp.controller;

import com.example.erp.model.Attendance;
import com.example.erp.repository.AttendanceRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/attendance")
@CrossOrigin(origins = {"http://localhost:8080", "http://localhost:5173"})
public class AttendanceController {

    @Autowired
    private AttendanceRepository attendanceRepository;

    @GetMapping
    public ResponseEntity<List<Attendance>> getByDate(
            @RequestParam("date") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date
    ) {
        return ResponseEntity.ok(attendanceRepository.findAllByDate(date));
    }

    @PostMapping("/mark")
    public ResponseEntity<Attendance> mark(
            @RequestParam("studentId") Long studentId,
            @RequestParam("date") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam("status") String status
    ) {
        Attendance attendance = attendanceRepository
                .findByStudentIdAndDate(studentId, date)
                .orElse(new Attendance(studentId, date, status));
        attendance.setStatus(status);
        attendance.setUpdatedAt(OffsetDateTime.now());
        return ResponseEntity.ok(attendanceRepository.save(attendance));
    }
}


