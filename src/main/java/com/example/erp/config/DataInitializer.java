package com.example.erp.config;

import com.example.erp.model.Feature;
import com.example.erp.model.Role;
import com.example.erp.model.Student;
import com.example.erp.repository.FeatureRepository;
import com.example.erp.repository.RoleRepository;
import com.example.erp.repository.StudentRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

@Configuration
public class DataInitializer {
    @Bean
    CommandLineRunner initRolesAndFeatures(RoleRepository roleRepository, FeatureRepository featureRepository, StudentRepository studentRepository) {
        return args -> {
            // Initialize roles
            if (roleRepository.count() == 0) {
                List<Role> defaultRoles = Arrays.asList(
                        createRole("Super Admin", "Full system access with all privileges", 1, "bg-red-500", Arrays.asList("all"), 2),
                        createRole("Admin", "Administrative access to most features", 2, "bg-purple-500", Arrays.asList("user_management", "settings", "reports"), 6),
                        createRole("Principal", "School principal with management access", 3, "bg-blue-500", Arrays.asList("academics", "staff_management", "reports"), 4),
                        createRole("Teacher", "Teaching staff with academic access", 4, "bg-green-500", Arrays.asList("students", "academics", "attendance"), 34),
                        createRole("Student", "Student access to learning materials", 5, "bg-orange-500", Arrays.asList("view_schedule", "assignments", "grades"), 89)
                );
                roleRepository.saveAll(defaultRoles);
            }
            // Initialize features
            if (featureRepository.count() == 0) {
                Feature attendance = new Feature();
                attendance.setName("Attendance");
                attendance.setDescription("Track student attendance");
                attendance.setCategory("Academics");
                attendance.setType("feature");
                attendance.setParentId(null);
                attendance.setPath("/attendance");
                featureRepository.save(attendance);

                Feature reportCard = new Feature();
                reportCard.setName("Report Card");
                reportCard.setDescription("View student report cards");
                reportCard.setCategory("Academics");
                reportCard.setType("feature");
                reportCard.setParentId(null);
                reportCard.setPath("/report-card");
                featureRepository.save(reportCard);

                Feature markAttendance = new Feature();
                markAttendance.setName("Mark Attendance");
                markAttendance.setDescription("Allow marking of attendance");
                markAttendance.setCategory("Academics");
                markAttendance.setType("feature");
                markAttendance.setParentId(null);
                markAttendance.setPath("/mark-attendance");
                featureRepository.save(markAttendance);
                // Add more features as needed
            }
            
            // Initialize sample students with barcodes for testing
            if (studentRepository.count() == 0) {
                List<Student> sampleStudents = Arrays.asList(
                    createStudent("John", "Doe", "john.doe@school.edu", "1234567890", LocalDate.of(2008, 5, 15), "10", "A", "Jane Doe", "0987654321", "123 Main St", "STU001"),
                    createStudent("Alice", "Smith", "alice.smith@school.edu", "1234567891", LocalDate.of(2008, 3, 22), "10", "A", "Bob Smith", "0987654322", "456 Oak Ave", "STU002"),
                    createStudent("Bob", "Johnson", "bob.johnson@school.edu", "1234567892", LocalDate.of(2008, 7, 10), "10", "B", "Carol Johnson", "0987654323", "789 Pine Rd", "STU003"),
                    createStudent("Carol", "Brown", "carol.brown@school.edu", "1234567893", LocalDate.of(2007, 9, 5), "11", "A", "David Brown", "0987654324", "321 Elm St", "STU004"),
                    createStudent("David", "Wilson", "david.wilson@school.edu", "1234567894", LocalDate.of(2007, 11, 18), "11", "B", "Emma Wilson", "0987654325", "654 Maple Ave", "STU005")
                );
                studentRepository.saveAll(sampleStudents);
            }
        };
    }

    private Role createRole(String name, String desc, int level, String color, List<String> perms, int userCount) {
        Role role = new Role();
        role.setName(name);
        role.setDescription(desc);
        role.setLevel(level);
        role.setColor(color);
        role.setPermissions(perms);
        role.setStatus("active");
        role.setUserCount(userCount);
        return role;
    }
    
    private Student createStudent(String firstName, String lastName, String email, String phone, 
                                 LocalDate dateOfBirth, String studentClass, String section, 
                                 String parentName, String parentPhone, String address, String barcode) {
        Student student = new Student();
        student.setFirstName(firstName);
        student.setLastName(lastName);
        student.setEmail(email);
        student.setPhone(phone);
        student.setDateOfBirth(dateOfBirth);
        student.setStudentClass(studentClass);
        student.setSection(section);
        student.setParentName(parentName);
        student.setParentPhone(parentPhone);
        student.setAddress(address);
        student.setBarcode(barcode);
        return student;
    }
}
