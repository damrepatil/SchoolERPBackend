package com.example.erp.controller;

import com.example.erp.model.Staff;
import com.example.erp.repository.StaffRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@CrossOrigin(origins = "http://localhost:8080")
@RestController
@RequestMapping("/api/staff")
public class StaffController {

    private final StaffRepository staffRepository;

    @Autowired
    public StaffController(StaffRepository staffRepository) {
        this.staffRepository = staffRepository;
    }

    @PostMapping
    public ResponseEntity<?> addStaff(@RequestBody Staff staff) {
        try {
            // Basic validation
            if (staff.getFirstName() == null || staff.getFirstName().trim().isEmpty()) {
                return ResponseEntity.badRequest().body("First name is required");
            }
            if (staff.getLastName() == null || staff.getLastName().trim().isEmpty()) {
                return ResponseEntity.badRequest().body("Last name is required");
            }
            if (staff.getDepartment() == null || staff.getDepartment().trim().isEmpty()) {
                return ResponseEntity.badRequest().body("Department is required");
            }
            if (staff.getRole() == null || staff.getRole().trim().isEmpty()) {
                return ResponseEntity.badRequest().body("Role is required");
            }

            Staff savedStaff = staffRepository.save(staff);
            return ResponseEntity.status(HttpStatus.CREATED).body(savedStaff);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error creating staff: " + e.getMessage());
        }
    }

    @GetMapping
    public ResponseEntity<List<Staff>> getAllStaff() {
        try {
            List<Staff> staffList = staffRepository.findAll();
            return ResponseEntity.ok(staffList);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<Staff> getStaffById(@PathVariable Long id) {
        try {
            Optional<Staff> staff = staffRepository.findById(id);
            return staff.map(ResponseEntity::ok)
                    .orElse(ResponseEntity.notFound().build());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateStaff(@PathVariable Long id, @RequestBody Staff staff) {
        try {
            if (!staffRepository.existsById(id)) {
                return ResponseEntity.notFound().build();
            }
            staff.setId(id);
            Staff updatedStaff = staffRepository.save(staff);
            return ResponseEntity.ok(updatedStaff);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error updating staff: " + e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteStaff(@PathVariable Long id) {
        try {
            if (!staffRepository.existsById(id)) {
                return ResponseEntity.notFound().build();
            }
            staffRepository.deleteById(id);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error deleting staff: " + e.getMessage());
        }
    }

    @GetMapping("/search")
    public ResponseEntity<List<Staff>> searchStaff(@RequestParam String query) {
        try {
            // Simple search implementation
            List<Staff> staffList = staffRepository.findAll().stream()
                    .filter(staff -> 
                        staff.getFirstName().toLowerCase().contains(query.toLowerCase()) ||
                        staff.getLastName().toLowerCase().contains(query.toLowerCase()) ||
                        (staff.getEmail() != null && staff.getEmail().toLowerCase().contains(query.toLowerCase())) ||
                        (staff.getDepartment() != null && staff.getDepartment().toLowerCase().contains(query.toLowerCase())) ||
                        (staff.getRole() != null && staff.getRole().toLowerCase().contains(query.toLowerCase()))
                    )
                    .toList();
            return ResponseEntity.ok(staffList);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/department/{department}")
    public ResponseEntity<List<Staff>> getStaffByDepartment(@PathVariable String department) {
        try {
            List<Staff> staffList = staffRepository.findAll().stream()
                    .filter(staff -> 
                        staff.getDepartment() != null && 
                        staff.getDepartment().equalsIgnoreCase(department)
                    )
                    .toList();
            return ResponseEntity.ok(staffList);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}
