package com.example.erp.repository;

import com.example.erp.model.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface StudentRepository extends JpaRepository<Student, Long> {
    
    Optional<Student> findByBarcode(String barcode);
    
    @Query("SELECT s FROM Student s WHERE s.barcode = :barcode")
    Optional<Student> findByBarcodeExact(@Param("barcode") String barcode);
    
    @Query("SELECT s FROM Student s WHERE s.barcode = :barcode OR s.id = :id")
    Optional<Student> findByBarcodeOrId(@Param("barcode") String barcode, @Param("id") Long id);
}
