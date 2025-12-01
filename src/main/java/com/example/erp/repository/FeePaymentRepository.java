package com.example.erp.repository;

import com.example.erp.model.FeePayment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FeePaymentRepository extends JpaRepository<FeePayment, Long> {
    
    // Find all paid or collected fees
    List<FeePayment> findByStatusIn(List<String> statuses);
    
    // Find by status
    List<FeePayment> findByStatus(String status);
    
    // Find paid fees (status = "Paid" or "Collected")
    List<FeePayment> findByStatusInOrderByPaymentDateDesc(List<String> statuses);
    
    // Find by student
    List<FeePayment> findByStudentId(Long studentId);
    
    // Find by student and status
    List<FeePayment> findByStudentIdAndStatusIn(Long studentId, List<String> statuses);
}


