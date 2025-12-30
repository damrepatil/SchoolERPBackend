# Academe Cloud Connect - Project Documentation

## Table of Contents
1. [Project Overview](#project-overview)
2. [Tech Stack](#tech-stack)
3. [API Documentation](#api-documentation)
4. [Database Schema](#database-schema)
5. [Setup Instructions](#setup-instructions)

---

## Project Overview

**Academe Cloud Connect** is a comprehensive Educational Resource Planning (ERP) system designed for schools and educational institutions. The system provides end-to-end management of academic operations including student management, staff management, attendance tracking, fee management, grading, timetable management, and more.

### Key Features
- **Student Management**: Complete student information management with barcode/QR code support
- **Staff Management**: Staff records, departments, and employee information
- **Attendance Tracking**: QR code-based attendance marking with multiple methods
- **Academic Management**: Classes, subjects, timetables, and syllabus management
- **Fee Management**: Fee structures, payments, and collection tracking
- **Grading System**: Comprehensive grading with multiple assessment types
- **User & Role Management**: Role-based access control with feature permissions
- **Location Management**: Multi-location support for institutions

### Architecture
- **Frontend**: React + TypeScript + Vite (Port: 5173 or 8080)
- **Backend**: Spring Boot REST API (Port: 8081)
- **Database**: MySQL 8.x (Port: 3306)

---

## Tech Stack

### Backend
- **Framework**: Spring Boot 3.5.5
- **Language**: Java 17
- **Build Tool**: Maven 3.6+
- **ORM**: Spring Data JPA / Hibernate
- **Database**: MySQL 8.x
- **Connection Pool**: HikariCP (default)
- **Validation**: Spring Boot Validation
- **Server Port**: 8081

### Frontend
- **Framework**: React 18.3.1
- **Language**: TypeScript 5.5.3
- **Build Tool**: Vite 5.4.1
- **UI Library**: 
  - Radix UI components
  - Material-UI (MUI) 7.1.1
  - Tailwind CSS 3.4.11
  - shadcn/ui components
- **State Management**: Redux Toolkit 2.8.2
- **Data Fetching**: TanStack React Query 5.56.2
- **HTTP Client**: Axios 1.10.0
- **Routing**: React Router DOM 6.26.2
- **Forms**: React Hook Form 7.53.0 + Zod 3.23.8
- **Charts**: Recharts 2.12.7
- **Utilities**: 
  - date-fns 3.6.0
  - jsbarcode 3.12.1 (barcode generation)
  - qrcode 1.5.4 (QR code generation)

---

## API Documentation

**Base URL**: `http://localhost:8081/api`

All endpoints support CORS from `http://localhost:5173` and `http://localhost:8080`.

### Authentication Endpoints

#### `POST /api/auth/login`
Login user with email and password.

**Request Body:**
```json
{
  "email": "user@example.com",
  "password": "password123"
}
```

**Response:**
```json
{
  "id": 1,
  "name": "John Doe",
  "email": "user@example.com",
  "role": "admin",
  "firstLogin": false
}
```

#### `POST /api/auth/set-password`
Set new password for user (first login).

**Request Body:**
```json
{
  "email": "user@example.com",
  "newPassword": "newpassword123"
}
```

#### `PUT /api/auth/users/{id}/role`
Update user role by ID.

**Request Body:**
```json
{
  "role": "teacher"
}
```

---

### Student Management Endpoints

#### `GET /api/students`
Get all students.

**Response:** Array of Student objects

#### `GET /api/students/{id}`
Get student by ID.

#### `POST /api/students`
Create a new student.

**Request Body:**
```json
{
  "firstName": "John",
  "lastName": "Doe",
  "email": "john.doe@example.com",
  "phone": "1234567890",
  "dateOfBirth": "2005-05-15",
  "class": "10",
  "section": "A",
  "parentName": "Jane Doe",
  "parentPhone": "0987654321",
  "address": "123 Main St, City",
  "barcode": "AC-2024-0001"
}
```

#### `PUT /api/students/{id}`
Update student by ID.

#### `DELETE /api/students/{id}`
Delete student by ID.

#### `GET /api/students/search?query={searchTerm}`
Search students by name or email.

#### `GET /api/students/barcode/{barcode}`
Get student by barcode.

#### `POST /api/students/assign-barcodes`
Assign barcodes to students without one.

#### `POST /api/students/regenerate-barcodes`
Regenerate all student barcodes.

---

### Staff Management Endpoints

#### `GET /api/staff`
Get all staff members.

#### `GET /api/staff/{id}`
Get staff by ID.

#### `POST /api/staff`
Create a new staff member.

**Request Body:**
```json
{
  "firstName": "Jane",
  "lastName": "Smith",
  "email": "jane.smith@example.com",
  "phone": "1234567890",
  "department": "Mathematics",
  "role": "Teacher",
  "employeeId": "EMP001",
  "dateOfBirth": "1985-01-15",
  "hireDate": "2020-01-01"
}
```

#### `PUT /api/staff/{id}`
Update staff by ID.

#### `DELETE /api/staff/{id}`
Delete staff by ID.

#### `GET /api/staff/search?query={searchTerm}`
Search staff by name, email, department, or role.

#### `GET /api/staff/department/{department}`
Get staff by department.

---

### User Management Endpoints

#### `GET /api/users`
Get all users.

#### `GET /api/users/{id}`
Get user by ID.

#### `POST /api/users`
Create a new user.

**Request Body:**
```json
{
  "firstName": "Admin",
  "lastName": "User",
  "email": "admin@example.com",
  "password": "password123",
  "role": "admin",
  "department": "IT",
  "status": "active"
}
```

#### `PUT /api/users/{id}`
Update user by ID.

#### `DELETE /api/users/{id}`
Delete user by ID.

#### `GET /api/users/search?query={searchTerm}`
Search users by name, email, or department.

---

### Attendance Management Endpoints

#### `GET /api/attendance?date={YYYY-MM-DD}`
Get attendance records for a specific date.

**Query Parameters:**
- `date` (required): Date in ISO format (YYYY-MM-DD)

#### `POST /api/attendance/mark`
Mark attendance for a student.

**Query Parameters:**
- `studentId` (required): Student ID
- `date` (required): Date in ISO format
- `status` (required): "present", "absent", or "late"

#### `POST /api/attendance/scan`
Mark attendance by scanning barcode/QR code.

**Query Parameters:**
- `barcode` (required): Student barcode
- `date` (optional): Date in ISO format (defaults to today)

**Response:**
```json
{
  "success": true,
  "message": "Attendance marked successfully",
  "attendance": { ... },
  "student": {
    "id": 1,
    "name": "John Doe",
    "class": "10",
    "section": "A"
  }
}
```

---

### Academic Management Endpoints

#### Classes

##### `GET /api/academics/classes`
Get all academic classes.

##### `GET /api/academics/classes/{id}`
Get class by ID.

##### `POST /api/academics/classes`
Create a new academic class.

**Request Body:**
```json
{
  "name": "10th Grade - Section A",
  "grade": "10",
  "section": "A",
  "room": "Room 101",
  "classTeacher": "Jane Smith",
  "studentCount": 30,
  "description": "Mathematics and Science focused class"
}
```

##### `PUT /api/academics/classes/{id}`
Update class by ID.

##### `DELETE /api/academics/classes/{id}`
Delete class by ID.

#### Timetable

##### `GET /api/academics/classes/{classId}/timetable`
Get timetable for a class.

##### `POST /api/academics/classes/{classId}/timetable`
Add timetable entries for a class.

**Request Body:** Array of TimetableEntry objects
```json
[
  {
    "dayOfWeek": "Monday",
    "period": 1,
    "startTime": "09:00",
    "endTime": "10:00",
    "subject": "Mathematics",
    "teacher": "Jane Smith",
    "room": "Room 101"
  }
]
```

##### `PUT /api/academics/timetable/{entryId}`
Update timetable entry.

##### `DELETE /api/academics/timetable/{entryId}`
Delete timetable entry.

#### Subjects

##### `GET /api/academics/subjects`
Get all subjects.

##### `GET /api/academics/subjects/active`
Get all active subjects.

##### `GET /api/academics/subjects/{id}`
Get subject by ID.

##### `POST /api/academics/subjects`
Create a new subject.

**Request Body:**
```json
{
  "name": "Mathematics",
  "code": "MATH101",
  "description": "Advanced Mathematics",
  "category": "Core",
  "isActive": true
}
```

##### `PUT /api/academics/subjects/{id}`
Update subject by ID.

##### `DELETE /api/academics/subjects/{id}`
Delete subject by ID.

#### Syllabus

##### `GET /api/academics/classes/{classId}/syllabus`
Get syllabus files for a class.

##### `POST /api/academics/classes/{classId}/syllabus`
Upload syllabus file (multipart/form-data).

**Form Data:**
- `title` (required): Syllabus title
- `description` (optional): Description
- `subject` (optional): Subject name
- `term` (optional): Term/Semester
- `file` (required): PDF or document file (max 50MB)

##### `GET /api/academics/syllabus/{syllabusId}/download`
Download syllabus file.

##### `DELETE /api/academics/syllabus/{syllabusId}`
Delete syllabus file.

---

### Fee Management Endpoints

#### Fee Structures

##### `GET /api/fees/structures`
Get all fee structures.

##### `POST /api/fees/structures`
Create a new fee structure.

**Request Body:**
```json
{
  "name": "Tuition Fee",
  "category": "tuition",
  "amount": 5000.00,
  "classLevel": "All Classes",
  "frequency": "monthly",
  "active": true
}
```

##### `PUT /api/fees/structures/{id}`
Update fee structure.

##### `DELETE /api/fees/structures/{id}`
Delete fee structure.

#### Fee Payments

##### `GET /api/fees/payments`
Get all fee payments.

##### `GET /api/fees/payments/collected`
Get all collected fees (status: "Paid" or "Collected").

##### `GET /api/fees/payments/pending`
Get all pending fees.

##### `GET /api/fees/payments/{id}`
Get fee payment by ID.

##### `POST /api/fees/payments`
Create a new fee payment.

**Request Body:**
```json
{
  "student": { "id": 1 },
  "feeStructure": { "id": 1 },
  "amount": 5000.00,
  "status": "Paid",
  "dueDate": "2024-02-01",
  "paymentDate": "2024-01-15",
  "paymentMethod": "Online",
  "transactionId": "TXN123456"
}
```

##### `PUT /api/fees/payments/{id}`
Update fee payment.

##### `DELETE /api/fees/payments/{id}`
Delete fee payment.

---

### Grading Endpoints

#### `GET /api/grades`
Get all grades.

#### `GET /api/grades/{id}`
Get grade by ID.

#### `GET /api/grades/student/{studentId}`
Get all grades for a student.

#### `GET /api/grades/class/{classId}`
Get all grades for a class.

#### `GET /api/grades/class/{classId}/subject/{subjectId}`
Get grades by class and subject.

#### `GET /api/grades/student/{studentId}/subject/{subjectId}`
Get grades by student and subject.

#### `GET /api/grades/student/{studentId}/subject/{subjectId}/average`
Get average grade for a student in a subject.

#### `POST /api/grades`
Create a new grade.

**Request Body:**
```json
{
  "student": { "id": 1 },
  "subject": { "id": 1 },
  "academicClass": { "id": 1 },
  "assessmentType": "Exam",
  "assessmentName": "Midterm Exam",
  "marksObtained": 85.0,
  "maxMarks": 100.0,
  "weightage": 0.3,
  "assessmentDate": "2024-01-15",
  "term": "Term 1",
  "academicYear": "2024-2025"
}
```

#### `POST /api/grades/bulk`
Create multiple grades at once.

**Request Body:** Array of Grade objects

#### `PUT /api/grades/{id}`
Update grade by ID.

#### `DELETE /api/grades/{id}`
Delete grade by ID.

---

### Role & Permission Management Endpoints

#### Roles

##### `GET /api/roles`
Get all roles.

##### `POST /api/roles`
Create a new role.

**Request Body:**
```json
{
  "name": "Teacher",
  "description": "Teaching staff role",
  "level": 2,
  "color": "bg-blue-500",
  "status": "active",
  "permissions": ["view_students", "edit_grades"]
}
```

##### `PUT /api/roles/{id}`
Update role by ID.

##### `DELETE /api/roles/{id}`
Delete role by ID.

#### Features

##### `GET /api/features`
Get all features.

##### `POST /api/features`
Create a new feature.

**Request Body:**
```json
{
  "name": "Student Management",
  "description": "Manage student records",
  "category": "Academic",
  "type": "module",
  "path": "/students"
}
```

##### `POST /api/features/bulk`
Create multiple features at once.

##### `PUT /api/features/{id}`
Update feature by ID.

##### `DELETE /api/features/{id}`
Delete feature by ID.

#### Role-Feature Permissions

##### `GET /api/role-permissions?roleId={roleId}`
Get permissions for a role (or all if roleId not provided).

##### `POST /api/role-permissions/bulk`
Bulk upsert role-feature permissions.

**Request Body:** Array of RoleFeaturePermission objects
```json
[
  {
    "roleId": 1,
    "featureId": 1,
    "canView": true,
    "canCreate": true,
    "canEdit": true,
    "canDelete": false
  }
]
```

---

### Location Management Endpoints

#### `GET /api/locations`
Get all locations.

#### `GET /api/locations/{id}`
Get location by ID.

#### `POST /api/locations`
Create a new location.

**Request Body:**
```json
{
  "name": "Main Campus",
  "type": "Campus",
  "zone": "North Zone",
  "description": "Primary campus location"
}
```

#### `PUT /api/locations/{id}`
Update location by ID.

#### `DELETE /api/locations/{id}`
Delete location by ID.

---

### Test/Health Check Endpoints

#### `GET /api/test/health`
Health check endpoint.

**Response:** "Backend is running!"

#### `GET /api/test/hello`
Simple hello message.

**Response:** "Hello from ERP Backend!"

#### `GET /api/test/db-status`
Check database connection status.

**Response:** "Database connected! Total students: {count}"

#### `GET /api/test/students-count`
Get total student count.

#### `GET /api/test/staff-count`
Get total staff count.

#### `GET /api/test/db-test`
Test database connection.

#### `GET /api/test/schema`
Get database schema information.

---

## Database Schema

### Database Configuration
- **Database Name**: `schooldb`
- **Character Set**: `utf8mb4`
- **Collation**: `utf8mb4_unicode_ci`
- **Engine**: InnoDB

### Tables Overview

#### 1. `users`
User accounts for system access.

| Column | Type | Constraints | Description |
|--------|------|-------------|-------------|
| id | BIGINT | PRIMARY KEY, AUTO_INCREMENT | User ID |
| first_name | VARCHAR(255) | NOT NULL | First name |
| last_name | VARCHAR(255) | NOT NULL | Last name |
| email | VARCHAR(255) | NOT NULL, UNIQUE | Email address |
| password | VARCHAR(255) | NOT NULL | Password (plain text - should be hashed in production) |
| role | VARCHAR(255) | NOT NULL | User role |
| department | VARCHAR(255) | NOT NULL | Department |
| status | VARCHAR(255) | DEFAULT 'active' | Account status |
| last_login | VARCHAR(255) | | Last login timestamp |
| created_at | VARCHAR(255) | | Creation timestamp |
| first_login | TINYINT(1) | DEFAULT 1 | First login flag |

#### 2. `students`
Student information and records.

| Column | Type | Constraints | Description |
|--------|------|-------------|-------------|
| id | BIGINT | PRIMARY KEY, AUTO_INCREMENT | Student ID |
| first_name | VARCHAR(255) | | First name |
| last_name | VARCHAR(255) | | Last name |
| email | VARCHAR(255) | | Email address |
| phone | VARCHAR(255) | | Phone number |
| date_of_birth | DATE | | Date of birth |
| student_class | VARCHAR(255) | | Class/Grade |
| section | VARCHAR(255) | | Section |
| parent_name | VARCHAR(255) | | Parent/Guardian name |
| parent_phone | VARCHAR(255) | | Parent phone |
| address | VARCHAR(500) | | Address |
| barcode | VARCHAR(255) | UNIQUE | Barcode/QR code identifier |

#### 3. `staff`
Staff member information.

| Column | Type | Constraints | Description |
|--------|------|-------------|-------------|
| id | BIGINT | PRIMARY KEY, AUTO_INCREMENT | Staff ID |
| first_name | VARCHAR(255) | | First name |
| last_name | VARCHAR(255) | | Last name |
| email | VARCHAR(255) | | Email address |
| phone | VARCHAR(255) | | Phone number |
| address | VARCHAR(255) | | Address |
| date_of_birth | DATE | | Date of birth |
| department | VARCHAR(255) | | Department |
| role | VARCHAR(255) | | Job role |
| employee_id | VARCHAR(255) | | Employee ID |
| salary | VARCHAR(255) | | Salary |
| hire_date | DATE | | Hire date |
| qualification | VARCHAR(255) | | Qualifications |
| emergency_contact | VARCHAR(255) | | Emergency contact name |
| emergency_phone | VARCHAR(255) | | Emergency contact phone |

#### 4. `academic_classes`
Academic class information.

| Column | Type | Constraints | Description |
|--------|------|-------------|-------------|
| id | BIGINT | PRIMARY KEY, AUTO_INCREMENT | Class ID |
| name | VARCHAR(255) | NOT NULL, UNIQUE | Class name |
| grade | VARCHAR(255) | | Grade level |
| section | VARCHAR(255) | | Section |
| room | VARCHAR(255) | | Room number |
| class_teacher | VARCHAR(255) | | Class teacher name |
| student_count | INT | | Number of students |
| description | VARCHAR(2000) | | Description |

#### 5. `subjects`
Subject/course information.

| Column | Type | Constraints | Description |
|--------|------|-------------|-------------|
| id | BIGINT | PRIMARY KEY, AUTO_INCREMENT | Subject ID |
| name | VARCHAR(255) | NOT NULL, UNIQUE | Subject name |
| code | VARCHAR(255) | | Subject code |
| description | VARCHAR(255) | | Description |
| category | VARCHAR(255) | | Category (Core, Elective, Optional) |
| is_active | TINYINT(1) | DEFAULT 1 | Active status |

#### 6. `timetable_entries`
Class timetable entries.

| Column | Type | Constraints | Description |
|--------|------|-------------|-------------|
| id | BIGINT | PRIMARY KEY, AUTO_INCREMENT | Entry ID |
| class_id | BIGINT | NOT NULL, FK → academic_classes | Class ID |
| day_of_week | VARCHAR(255) | NOT NULL | Day of week |
| period | INT | NOT NULL | Period number |
| start_time | VARCHAR(255) | | Start time (HH:mm) |
| end_time | VARCHAR(255) | | End time (HH:mm) |
| subject | VARCHAR(255) | | Subject name |
| teacher | VARCHAR(255) | | Teacher name |
| room | VARCHAR(255) | | Room number |
| description | VARCHAR(255) | | Description |

**Foreign Keys:**
- `class_id` → `academic_classes(id)` ON DELETE CASCADE

#### 7. `syllabus`
Syllabus files and documents.

| Column | Type | Constraints | Description |
|--------|------|-------------|-------------|
| id | BIGINT | PRIMARY KEY, AUTO_INCREMENT | Syllabus ID |
| class_id | BIGINT | NOT NULL, FK → academic_classes | Class ID |
| title | VARCHAR(255) | | Title |
| subject | VARCHAR(255) | | Subject |
| term | VARCHAR(255) | | Term/Semester |
| description | VARCHAR(2000) | | Description |
| file_name | VARCHAR(255) | | File name |
| file_type | VARCHAR(255) | | MIME type |
| file_size | BIGINT | | File size in bytes |
| uploaded_at | DATETIME | | Upload timestamp |
| file_data | LONGBLOB | | File binary data |

**Foreign Keys:**
- `class_id` → `academic_classes(id)` ON DELETE CASCADE

#### 8. `fee_structures`
Fee structure definitions.

| Column | Type | Constraints | Description |
|--------|------|-------------|-------------|
| id | BIGINT | PRIMARY KEY, AUTO_INCREMENT | Fee structure ID |
| name | VARCHAR(255) | NOT NULL | Fee name |
| category | VARCHAR(255) | NOT NULL | Category (tuition, transport, etc.) |
| amount | DOUBLE | NOT NULL | Fee amount |
| class_level | VARCHAR(255) | | Applicable class level |
| frequency | VARCHAR(255) | NOT NULL | Frequency (monthly, quarterly, annually, one-time) |
| active | TINYINT(1) | DEFAULT 1 | Active status |

#### 9. `fee_payments`
Fee payment records.

| Column | Type | Constraints | Description |
|--------|------|-------------|-------------|
| id | BIGINT | PRIMARY KEY, AUTO_INCREMENT | Payment ID |
| student_id | BIGINT | NOT NULL, FK → students | Student ID |
| fee_structure_id | BIGINT | NOT NULL, FK → fee_structures | Fee structure ID |
| amount | DOUBLE | NOT NULL | Payment amount |
| status | VARCHAR(255) | NOT NULL | Status (Paid, Pending, Overdue, Collected) |
| due_date | DATE | | Due date |
| payment_date | DATE | | Payment date |
| payment_method | VARCHAR(255) | | Payment method (Cash, Card, Online, Bank Transfer) |
| transaction_id | VARCHAR(255) | | Transaction ID |
| notes | VARCHAR(1000) | | Notes |
| created_at | DATETIME | | Creation timestamp |
| updated_at | DATETIME | | Update timestamp |

**Foreign Keys:**
- `student_id` → `students(id)` ON DELETE CASCADE
- `fee_structure_id` → `fee_structures(id)` ON DELETE CASCADE

#### 10. `grades`
Student grades and assessments.

| Column | Type | Constraints | Description |
|--------|------|-------------|-------------|
| id | BIGINT | PRIMARY KEY, AUTO_INCREMENT | Grade ID |
| student_id | BIGINT | NOT NULL, FK → students | Student ID |
| subject_id | BIGINT | NOT NULL, FK → subjects | Subject ID |
| class_id | BIGINT | NOT NULL, FK → academic_classes | Class ID |
| assessment_type | VARCHAR(255) | NOT NULL | Type (Exam, Quiz, Assignment, Project, etc.) |
| assessment_name | VARCHAR(255) | NOT NULL | Assessment name |
| marks_obtained | DOUBLE | NOT NULL | Marks obtained |
| max_marks | DOUBLE | NOT NULL | Maximum marks |
| percentage | DOUBLE | | Calculated percentage |
| letter_grade | VARCHAR(255) | | Letter grade (A+, A, B+, etc.) |
| weightage | DOUBLE | | Weight in final grade |
| assessment_date | DATE | | Assessment date |
| due_date | DATE | | Due date |
| remarks | VARCHAR(1000) | | Remarks |
| term | VARCHAR(255) | | Term (Term 1, Semester 1, etc.) |
| academic_year | VARCHAR(255) | | Academic year |
| created_at | DATETIME | | Creation timestamp |
| updated_at | DATETIME | | Update timestamp |

**Foreign Keys:**
- `student_id` → `students(id)` ON DELETE CASCADE
- `subject_id` → `subjects(id)` ON DELETE CASCADE
- `class_id` → `academic_classes(id)` ON DELETE CASCADE

#### 11. `attendance`
Student attendance records.

| Column | Type | Constraints | Description |
|--------|------|-------------|-------------|
| id | BIGINT | PRIMARY KEY, AUTO_INCREMENT | Attendance ID |
| student_id | BIGINT | FK → students | Student ID |
| attendance_date | DATE | NOT NULL | Attendance date |
| date | DATE | NOT NULL | Date (duplicate column) |
| status | VARCHAR(255) | NOT NULL | Status (present, absent, late) |
| method | VARCHAR(255) | NOT NULL | Method (qr_code, manual, biometric, rfid) |
| marked_at | DATETIME | | Marking timestamp |

**Foreign Keys:**
- `student_id` → `students(id)` ON DELETE CASCADE

**Unique Constraints:**
- `(student_id, attendance_date)` - One record per student per day

#### 12. `locations`
Location information.

| Column | Type | Constraints | Description |
|--------|------|-------------|-------------|
| id | BIGINT | PRIMARY KEY, AUTO_INCREMENT | Location ID |
| name | VARCHAR(255) | | Location name |
| type | VARCHAR(255) | | Location type |
| zone | VARCHAR(255) | | Zone |
| description | VARCHAR(2000) | | Description |

#### 13. `feature`
System features/modules.

| Column | Type | Constraints | Description |
|--------|------|-------------|-------------|
| id | BIGINT | PRIMARY KEY, AUTO_INCREMENT | Feature ID |
| name | VARCHAR(255) | | Feature name |
| description | VARCHAR(255) | | Description |
| category | VARCHAR(255) | | Category |
| type | VARCHAR(255) | | Type (module, feature) |
| parent_id | VARCHAR(255) | | Parent feature ID |
| path | VARCHAR(255) | | Frontend route path |

#### 14. `roles`
User roles.

| Column | Type | Constraints | Description |
|--------|------|-------------|-------------|
| id | BIGINT | PRIMARY KEY, AUTO_INCREMENT | Role ID |
| name | VARCHAR(255) | NOT NULL | Role name |
| description | VARCHAR(255) | | Description |
| level | INT | | Role level (1-5) |
| color | VARCHAR(255) | | UI color code |
| user_count | INT | DEFAULT 0 | User count (display only) |
| status | VARCHAR(255) | DEFAULT 'active' | Status |

#### 15. `role_permissions`
Role permissions (element collection).

| Column | Type | Constraints | Description |
|--------|------|-------------|-------------|
| role_id | BIGINT | PRIMARY KEY, FK → roles | Role ID |
| permission | VARCHAR(255) | PRIMARY KEY | Permission string |

**Foreign Keys:**
- `role_id` → `roles(id)` ON DELETE CASCADE

#### 16. `role_feature_permission`
Role-feature permission mappings.

| Column | Type | Constraints | Description |
|--------|------|-------------|-------------|
| id | BIGINT | PRIMARY KEY, AUTO_INCREMENT | Permission ID |
| role_id | BIGINT | NOT NULL, FK → roles | Role ID |
| feature_id | BIGINT | NOT NULL, FK → feature | Feature ID |
| can_view | TINYINT(1) | | Can view permission |
| can_create | TINYINT(1) | | Can create permission |
| can_edit | TINYINT(1) | | Can edit permission |
| can_delete | TINYINT(1) | | Can delete permission |

**Foreign Keys:**
- `role_id` → `roles(id)` ON DELETE CASCADE
- `feature_id` → `feature(id)` ON DELETE CASCADE

**Unique Constraints:**
- `(role_id, feature_id)` - One permission record per role-feature pair

---

## Setup Instructions

### Prerequisites
- Java 17 or higher
- Maven 3.6 or higher
- MySQL 8.0 or higher
- Node.js 18+ and npm (for frontend)

### Database Setup

1. **Create Database and User:**
   ```sql
   CREATE DATABASE schooldb CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
   CREATE USER 'erpuser'@'localhost' IDENTIFIED BY 'manthan';
   GRANT ALL PRIVILEGES ON schooldb.* TO 'erpuser'@'localhost';
   FLUSH PRIVILEGES;
   ```

2. **Import Database Schema:**
   ```bash
   mysql -u erpuser -p schooldb < database_export.sql
   ```
   Or use the SQL file directly in MySQL client.

### Backend Setup

1. **Navigate to backend directory:**
   ```bash
   cd academe-cloud-connect-backend/academe-cloud-connect-backend
   ```

2. **Configure database (if needed):**
   Edit `src/main/resources/application.properties`:
   ```properties
   spring.datasource.url=jdbc:mysql://localhost:3306/schooldb?useSSL=false&serverTimezone=UTC
   spring.datasource.username=erpuser
   spring.datasource.password=manthan
   ```

3. **Build and run:**
   ```bash
   mvn clean compile
   mvn spring-boot:run
   ```

   Backend will start on `http://localhost:8081`

### Frontend Setup

1. **Navigate to frontend directory:**
   ```bash
   cd academe-cloud-connect-main
   ```

2. **Install dependencies:**
   ```bash
   npm install
   ```

3. **Run development server:**
   ```bash
   npm run dev
   ```

   Frontend will start on `http://localhost:5173` (or configured port)

### Verification

1. **Test backend health:**
   ```bash
   curl http://localhost:8081/api/test/health
   ```

2. **Test database connection:**
   ```bash
   curl http://localhost:8081/api/test/db-status
   ```

3. **Access frontend:**
   Open browser to `http://localhost:5173`

---

## Additional Notes

### Security Considerations
- **Password Storage**: Currently passwords are stored in plain text. For production, implement password hashing (BCrypt recommended).
- **Authentication**: Consider implementing JWT tokens for stateless authentication.
- **CORS**: CORS is configured for development. Adjust for production environments.
- **SQL Injection**: Using JPA/Hibernate provides protection, but always validate user inputs.

### Performance Optimization
- **Connection Pooling**: HikariCP is configured by default. Tune pool size based on load.
- **Lazy Loading**: Many relationships use LAZY fetching. Be mindful of N+1 query issues.
- **Indexing**: Foreign keys are automatically indexed. Consider additional indexes for frequently queried columns.

### File Upload Limits
- Maximum file size: 50MB (configurable in `application.properties`)
- Supported file types: Any (validated by frontend)

### Date Formats
- API expects dates in ISO format: `YYYY-MM-DD`
- Timestamps: `YYYY-MM-DD'T'HH:mm:ss`

---

**Last Updated**: 2024
**Version**: 1.0.0


