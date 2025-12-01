package com.example.erp.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "attendance", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"student_id", "attendance_date"})
})
public class Attendance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "student_id")
    private Long studentId;

    @Column(name = "attendance_date", nullable = false)
    private LocalDate date;

    @Column(name = "date", nullable = false)
    private LocalDate date2;

    @Column(name = "status", nullable = false)
    private String status; // "present", "absent", "late"

    @Column(name = "method", nullable = false)
    private String method; // "qr_code", "manual", "biometric", "rfid"

    @Column(name = "marked_at")
    private LocalDateTime markedAt;

    public Attendance() {}

    public Attendance(Long studentId, LocalDate date, String status) {
        this.studentId = studentId;
        this.date = date;
        this.date2 = date; // Set both date columns to the same value
        this.status = status;
        this.method = "qr_code"; // Default method for QR code scanning
        this.markedAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getStudentId() {
        return studentId;
    }

    public void setStudentId(Long studentId) {
        this.studentId = studentId;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
        this.date2 = date; // Update both date columns
    }

    public LocalDate getDate2() {
        return date2;
    }

    public void setDate2(LocalDate date2) {
        this.date2 = date2;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getMethod() {
        return method;
    }

    public void setMethod(String method) {
        this.method = method;
    }

    public LocalDateTime getMarkedAt() {
        return markedAt;
    }

    public void setMarkedAt(LocalDateTime markedAt) {
        this.markedAt = markedAt;
    }
}


