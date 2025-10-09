package com.example.erp.config;

import com.example.erp.model.Feature;
import com.example.erp.model.Role;
import com.example.erp.repository.FeatureRepository;
import com.example.erp.repository.RoleRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Arrays;
import java.util.List;

@Configuration
public class DataInitializer {
    @Bean
    CommandLineRunner initRolesAndFeatures(RoleRepository roleRepository, FeatureRepository featureRepository) {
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
}
