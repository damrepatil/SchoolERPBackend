package com.example.erp.controller;

import com.example.erp.model.FeeStructure;
import com.example.erp.model.FeePayment;
import com.example.erp.model.Student;
import com.example.erp.repository.FeeStructureRepository;
import com.example.erp.repository.FeePaymentRepository;
import com.example.erp.repository.StudentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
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
@RequestMapping("/api/fees")
public class FeeController {

    private final FeeStructureRepository feeStructureRepository;
    private final FeePaymentRepository feePaymentRepository;
    private final StudentRepository studentRepository;

    @Autowired
    public FeeController(FeeStructureRepository feeStructureRepository, FeePaymentRepository feePaymentRepository, StudentRepository studentRepository) {
        this.feeStructureRepository = feeStructureRepository;
        this.feePaymentRepository = feePaymentRepository;
        this.studentRepository = studentRepository;
    }

    // ===== Fee Structure CRUD =====

    @GetMapping("/structures")
    public ResponseEntity<List<FeeStructure>> getAllFeeStructures() {
        try {
            List<FeeStructure> list = feeStructureRepository.findAll();
            return ResponseEntity.ok(list);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PostMapping("/structures")
    public ResponseEntity<?> createFeeStructure(@RequestBody FeeStructure feeStructure) {
        try {
            if (feeStructure.getName() == null || feeStructure.getName().trim().isEmpty()) {
                return ResponseEntity.badRequest().body("Fee name is required");
            }
            if (feeStructure.getCategory() == null || feeStructure.getCategory().trim().isEmpty()) {
                return ResponseEntity.badRequest().body("Category is required");
            }
            if (feeStructure.getAmount() == null || feeStructure.getAmount() < 0) {
                return ResponseEntity.badRequest().body("Amount must be a positive number");
            }
            if (feeStructure.getFrequency() == null || feeStructure.getFrequency().trim().isEmpty()) {
                return ResponseEntity.badRequest().body("Frequency is required");
            }

            if (feeStructure.getActive() == null) {
                feeStructure.setActive(true);
            }

            FeeStructure saved = feeStructureRepository.save(feeStructure);
            return ResponseEntity.status(HttpStatus.CREATED).body(saved);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error creating fee structure: " + e.getMessage());
        }
    }

    @PutMapping("/structures/{id}")
    public ResponseEntity<?> updateFeeStructure(@PathVariable Long id, @RequestBody FeeStructure feeStructure) {
        try {
            Optional<FeeStructure> existingOpt = feeStructureRepository.findById(id);
            if (existingOpt.isEmpty()) {
                return ResponseEntity.notFound().build();
            }

            FeeStructure existing = existingOpt.get();
            existing.setName(feeStructure.getName());
            existing.setCategory(feeStructure.getCategory());
            existing.setAmount(feeStructure.getAmount());
            existing.setClassLevel(feeStructure.getClassLevel());
            existing.setFrequency(feeStructure.getFrequency());
            existing.setActive(feeStructure.getActive() != null ? feeStructure.getActive() : existing.getActive());

            FeeStructure saved = feeStructureRepository.save(existing);
            return ResponseEntity.ok(saved);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error updating fee structure: " + e.getMessage());
        }
    }

    @DeleteMapping("/structures/{id}")
    public ResponseEntity<?> deleteFeeStructure(@PathVariable Long id) {
        try {
            if (!feeStructureRepository.existsById(id)) {
                return ResponseEntity.notFound().build();
            }
            feeStructureRepository.deleteById(id);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error deleting fee structure: " + e.getMessage());
        }
    }

    // ===== Fee Payment CRUD =====

    @GetMapping("/payments")
    public ResponseEntity<List<FeePayment>> getAllFeePayments() {
        try {
            List<FeePayment> payments = feePaymentRepository.findAll();
            return ResponseEntity.ok(payments);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/payments/collected")
    public ResponseEntity<List<FeePayment>> getCollectedFees() {
        try {
            // Get all fees with status "Paid" or "Collected"
            List<String> paidStatuses = Arrays.asList("Paid", "Collected");
            List<FeePayment> collectedFees = feePaymentRepository.findByStatusInOrderByPaymentDateDesc(paidStatuses);
            return ResponseEntity.ok(collectedFees);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(null);
        }
    }

    @GetMapping("/payments/pending")
    public ResponseEntity<List<FeePayment>> getPendingFees() {
        try {
            // Get all fees with status "Pending"
            List<FeePayment> pendingFees = feePaymentRepository.findByStatus("Pending");
            return ResponseEntity.ok(pendingFees);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(null);
        }
    }

    @GetMapping("/payments/{id}")
    public ResponseEntity<FeePayment> getFeePaymentById(@PathVariable Long id) {
        try {
            Optional<FeePayment> payment = feePaymentRepository.findById(id);
            return payment.map(ResponseEntity::ok)
                    .orElse(ResponseEntity.notFound().build());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PostMapping("/payments")
    public ResponseEntity<?> createFeePayment(@RequestBody FeePayment feePayment) {
        try {
            if (feePayment.getStudent() == null || feePayment.getStudent().getId() == null) {
                return ResponseEntity.badRequest().body("Student is required");
            }
            if (feePayment.getFeeStructure() == null || feePayment.getFeeStructure().getId() == null) {
                return ResponseEntity.badRequest().body("Fee structure is required");
            }
            if (feePayment.getAmount() == null || feePayment.getAmount() < 0) {
                return ResponseEntity.badRequest().body("Amount must be a positive number");
            }
            if (feePayment.getStatus() == null || feePayment.getStatus().trim().isEmpty()) {
                return ResponseEntity.badRequest().body("Status is required");
            }

            // Load Student entity from database
            Optional<Student> studentOpt = studentRepository.findById(feePayment.getStudent().getId());
            if (studentOpt.isEmpty()) {
                return ResponseEntity.badRequest().body("Student not found with id: " + feePayment.getStudent().getId());
            }

            // Load FeeStructure entity from database
            Optional<FeeStructure> feeStructureOpt = feeStructureRepository.findById(feePayment.getFeeStructure().getId());
            if (feeStructureOpt.isEmpty()) {
                return ResponseEntity.badRequest().body("Fee structure not found with id: " + feePayment.getFeeStructure().getId());
            }

            // Set the loaded entities
            feePayment.setStudent(studentOpt.get());
            feePayment.setFeeStructure(feeStructureOpt.get());

            // Set timestamps
            feePayment.setCreatedAt(java.time.LocalDateTime.now());
            feePayment.setUpdatedAt(java.time.LocalDateTime.now());

            FeePayment saved = feePaymentRepository.save(feePayment);
            return ResponseEntity.status(HttpStatus.CREATED).body(saved);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error creating fee payment: " + e.getMessage());
        }
    }

    @PutMapping("/payments/{id}")
    public ResponseEntity<?> updateFeePayment(@PathVariable Long id, @RequestBody FeePayment feePayment) {
        try {
            Optional<FeePayment> existingOpt = feePaymentRepository.findById(id);
            if (existingOpt.isEmpty()) {
                return ResponseEntity.notFound().build();
            }

            FeePayment existing = existingOpt.get();
            if (feePayment.getAmount() != null) {
                existing.setAmount(feePayment.getAmount());
            }
            if (feePayment.getStatus() != null) {
                existing.setStatus(feePayment.getStatus());
            }
            if (feePayment.getDueDate() != null) {
                existing.setDueDate(feePayment.getDueDate());
            }
            if (feePayment.getPaymentDate() != null) {
                existing.setPaymentDate(feePayment.getPaymentDate());
            }
            if (feePayment.getPaymentMethod() != null) {
                existing.setPaymentMethod(feePayment.getPaymentMethod());
            }
            if (feePayment.getTransactionId() != null) {
                existing.setTransactionId(feePayment.getTransactionId());
            }
            if (feePayment.getNotes() != null) {
                existing.setNotes(feePayment.getNotes());
            }
            existing.setUpdatedAt(java.time.LocalDateTime.now());

            FeePayment saved = feePaymentRepository.save(existing);
            return ResponseEntity.ok(saved);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error updating fee payment: " + e.getMessage());
        }
    }

    @DeleteMapping("/payments/{id}")
    public ResponseEntity<?> deleteFeePayment(@PathVariable Long id) {
        try {
            if (!feePaymentRepository.existsById(id)) {
                return ResponseEntity.notFound().build();
            }
            feePaymentRepository.deleteById(id);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error deleting fee payment: " + e.getMessage());
        }
    }
}


