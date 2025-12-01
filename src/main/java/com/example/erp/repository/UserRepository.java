package com.example.erp.repository;

import com.example.erp.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface UserRepository extends JpaRepository<User, Long> {
    List<User> findByRole(String role);
    List<User> findByStatus(String status);
    List<User> findByDepartment(String department);
    User findByEmail(String email);
}

