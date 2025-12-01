package com.example.erp.controller;

import com.example.erp.repository.StudentRepository;
import com.example.erp.repository.StaffRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/test")
@CrossOrigin(origins = "http://localhost:8080")
public class TestController {

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private StaffRepository staffRepository;
    
    @Autowired
    private DataSource dataSource;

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
    
    @GetMapping("/schema")
    public Map<String, Object> getSchema() {
        Map<String, Object> result = new HashMap<>();
        try (Connection connection = dataSource.getConnection()) {
            DatabaseMetaData metaData = connection.getMetaData();
            ResultSet tables = metaData.getTables(null, null, "attendance", null);
            
            if (tables.next()) {
                String tableName = tables.getString("TABLE_NAME");
                ResultSet columns = metaData.getColumns(null, null, tableName, null);
                
                List<Map<String, String>> columnInfo = new ArrayList<>();
                while (columns.next()) {
                    Map<String, String> column = new HashMap<>();
                    column.put("name", columns.getString("COLUMN_NAME"));
                    column.put("type", columns.getString("TYPE_NAME"));
                    column.put("nullable", columns.getString("IS_NULLABLE"));
                    column.put("default", columns.getString("COLUMN_DEF"));
                    columnInfo.add(column);
                }
                result.put("table", tableName);
                result.put("columns", columnInfo);
            }
        } catch (Exception e) {
            result.put("error", e.getMessage());
        }
        return result;
    }
}
