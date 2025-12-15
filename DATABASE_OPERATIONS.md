# Backend Database Setup & Tables

This file explains **only** how to run the MySQL database for the backend and lists the **table structures** used in this project.

---

## 1. How to Run the Database

- **Database engine**: MySQL 8.x (running on `localhost:3306`)
- **Database name**: `schooldb`
- **User**: `erpuser`
- **Password**: `manthan`

### 1.1 Create database and user

Run these commands in MySQL:

```sql
CREATE DATABASE schooldb CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE USER 'erpuser'@'localhost' IDENTIFIED BY 'manthan';
GRANT ALL PRIVILEGES ON schooldb.* TO 'erpuser'@'localhost';
FLUSH PRIVILEGES;
```

### 1.2 Spring Boot database config

The backend connects using this configuration (in `src/main/resources/application.properties`):

```text
spring.datasource.url=jdbc:mysql://localhost:3306/schooldb?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true&useUnicode=true&characterEncoding=UTF-8
spring.datasource.username=erpuser
spring.datasource.password=manthan
spring.jpa.hibernate.ddl-auto=update
```

> Start MySQL, then run the backend with `mvn spring-boot:run` from the backend folder. Hibernate will automatically create/update all tables from the entity classes.

---

## 2. Table Structures Used in This Project

Below is a summary of all main tables used by the backend. Column types are approximate MySQL types based on the JPA entities.

### 2.1 `users`

- `id` BIGINT PK, auto-increment  
- `first_name` VARCHAR(255), **NOT NULL**  
- `last_name` VARCHAR(255), **NOT NULL**  
- `email` VARCHAR(255), **UNIQUE, NOT NULL**  
- `password` VARCHAR(255), **NOT NULL**  
- `role` VARCHAR(255), **NOT NULL**  
- `department` VARCHAR(255), **NOT NULL**  
- `status` VARCHAR(255), default `'active'`  
- `last_login` VARCHAR(255)  
- `created_at` VARCHAR(255)  
- `first_login` TINYINT(1), default `1`

### 2.2 `students`

- `id` BIGINT PK, auto-increment  
- `first_name` VARCHAR(255)  
- `last_name` VARCHAR(255)  
- `email` VARCHAR(255)  
- `phone` VARCHAR(255)  
- `date_of_birth` DATE  
- `student_class` VARCHAR(255) (mapped from frontend field `class`)  
- `section` VARCHAR(255)  
- `parent_name` VARCHAR(255)  
- `parent_phone` VARCHAR(255)  
- `address` VARCHAR(500)  
- `barcode` VARCHAR(255), **UNIQUE**

### 2.3 `staff`

- `id` BIGINT PK, auto-increment  
- `first_name` VARCHAR(255)  
- `last_name` VARCHAR(255)  
- `email` VARCHAR(255)  
- `phone` VARCHAR(255)  
- `address` VARCHAR(255)  
- `date_of_birth` DATE  
- `department` VARCHAR(255)  
- `role` VARCHAR(255)  
- `employee_id` VARCHAR(255)  
- `salary` VARCHAR(255)  
- `hire_date` DATE  
- `qualification` VARCHAR(255)  
- `emergency_contact` VARCHAR(255)  
- `emergency_phone` VARCHAR(255)

### 2.4 `attendance`

- `id` BIGINT PK, auto-increment  
- `student_id` BIGINT, FK to `students.id` (logical; stored as a Long)  
- `attendance_date` DATE, **NOT NULL**  
- `date` DATE, **NOT NULL** (duplicate of attendance date)  
- `status` VARCHAR(255), **NOT NULL** (`present`, `absent`, `late`)  
- `method` VARCHAR(255), **NOT NULL** (`qr_code`, `manual`, `biometric`, `rfid`)  
- `marked_at` DATETIME  
- **Unique constraint** on (`student_id`, `attendance_date`)

### 2.5 `academic_classes`

- `id` BIGINT PK, auto-increment  
- `name` VARCHAR(255), **UNIQUE, NOT NULL**  
- `grade` VARCHAR(255)  
- `section` VARCHAR(255)  
- `room` VARCHAR(255)  
- `class_teacher` VARCHAR(255)  
- `student_count` INT  
- `description` VARCHAR(2000)

### 2.6 `timetable_entries`

- `id` BIGINT PK, auto-increment  
- `class_id` BIGINT, FK to `academic_classes.id`, **NOT NULL**  
- `day_of_week` VARCHAR(255), **NOT NULL**  
- `period` INT, **NOT NULL**  
- `start_time` VARCHAR(255)  
- `end_time` VARCHAR(255)  
- `subject` VARCHAR(255)  
- `teacher` VARCHAR(255)  
- `room` VARCHAR(255)  
- `description` VARCHAR(255)

### 2.7 `syllabus`

- `id` BIGINT PK, auto-increment  
- `class_id` BIGINT, FK to `academic_classes.id`, **NOT NULL**  
- `title` VARCHAR(255)  
- `subject` VARCHAR(255)  
- `term` VARCHAR(255)  
- `description` VARCHAR(2000)  
- `file_name` VARCHAR(255)  
- `file_type` VARCHAR(255)  
- `file_size` BIGINT  
- `uploaded_at` DATETIME  
- `file_data` LONGBLOB

### 2.8 `subjects`

- `id` BIGINT PK, auto-increment  
- `name` VARCHAR(255), **UNIQUE, NOT NULL**  
- `code` VARCHAR(255)  
- `description` VARCHAR(255)  
- `category` VARCHAR(255) (`Core`, `Elective`, `Optional`)  
- `is_active` TINYINT(1), default `1`

### 2.9 `fee_structures`

- `id` BIGINT PK, auto-increment  
- `name` VARCHAR(255), **NOT NULL**  
- `category` VARCHAR(255), **NOT NULL** (e.g. `tuition`, `transport`)  
- `amount` DOUBLE, **NOT NULL**  
- `class_level` VARCHAR(255)  
- `frequency` VARCHAR(255), **NOT NULL** (`monthly`, `quarterly`, `annually`, `one-time`)  
- `active` TINYINT(1), default `1`

### 2.10 `fee_payments`

- `id` BIGINT PK, auto-increment  
- `student_id` BIGINT, FK to `students.id`, **NOT NULL**  
- `fee_structure_id` BIGINT, FK to `fee_structures.id`, **NOT NULL**  
- `amount` DOUBLE, **NOT NULL**  
- `status` VARCHAR(255), **NOT NULL** (`Paid`, `Pending`, `Overdue`, `Collected`)  
- `due_date` DATE  
- `payment_date` DATE  
- `payment_method` VARCHAR(255) (`Cash`, `Card`, `Online`, `Bank Transfer`)  
- `transaction_id` VARCHAR(255)  
- `notes` VARCHAR(1000)  
- `created_at` DATETIME  
- `updated_at` DATETIME

### 2.11 `grades`

- `id` BIGINT PK, auto-increment  
- `student_id` BIGINT, FK to `students.id`, **NOT NULL**  
- `subject_id` BIGINT, FK to `subjects.id`, **NOT NULL**  
- `class_id` BIGINT, FK to `academic_classes.id`, **NOT NULL**  
- `assessment_type` VARCHAR(255), **NOT NULL**  
- `assessment_name` VARCHAR(255), **NOT NULL**  
- `marks_obtained` DOUBLE, **NOT NULL**  
- `max_marks` DOUBLE, **NOT NULL**  
- `percentage` DOUBLE  
- `letter_grade` VARCHAR(255)  
- `weightage` DOUBLE  
- `assessment_date` DATE  
- `due_date` DATE  
- `remarks` VARCHAR(1000)  
- `term` VARCHAR(255)  
- `academic_year` VARCHAR(255)  
- `created_at` DATETIME  
- `updated_at` DATETIME

### 2.12 `locations`

- `id` BIGINT PK, auto-increment  
- `name` VARCHAR(255)  
- `type` VARCHAR(255)  
- `zone` VARCHAR(255)  
- `description` VARCHAR(2000)

### 2.13 `features`

- `id` BIGINT PK, auto-increment  
- `name` VARCHAR(255)  
- `description` VARCHAR(255)  
- `category` VARCHAR(255)  
- `type` VARCHAR(255)  
- `parent_id` VARCHAR(255)  
- `path` VARCHAR(255)

### 2.14 `roles`

- `id` BIGINT PK, auto-increment  
- `name` VARCHAR(255), **NOT NULL**  
- `description` VARCHAR(255)  
- `level` INT  
- `color` VARCHAR(255)  
- `user_count` INT, default `0`  
- `status` VARCHAR(255), default `'active'`

#### 2.14.1 `role_permissions` (element collection)

- `role_id` BIGINT, FK to `roles.id`  
- `permission` VARCHAR(255)  

### 2.15 `role_feature_permission`

- `id` BIGINT PK, auto-increment  
- `role_id` BIGINT, **NOT NULL**  
- `feature_id` BIGINT, **NOT NULL**  
- `can_view` TINYINT(1)  
- `can_create` TINYINT(1)  
- `can_edit` TINYINT(1)  
- `can_delete` TINYINT(1)  
- **Unique constraint** on (`role_id`, `feature_id`)
