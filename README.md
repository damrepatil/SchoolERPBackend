# ERP Backend - Spring Boot Application

## Overview
This is a Spring Boot backend application for the Academe Cloud Connect ERP system. It provides REST API endpoints for managing students and other educational resources.

## Prerequisites
- Java 17 or higher
- Maven 3.6 or higher
- MySQL 8.0 or higher

## Setup Instructions

### 1. Database Setup
1. Create a MySQL database named `schooldb`
2. Create a user `erpuser` with password `manthan`
3. Grant all privileges on `schooldb` to `erpuser`

```sql
CREATE DATABASE schooldb;
CREATE USER 'erpuser'@'localhost' IDENTIFIED BY 'manthan';
GRANT ALL PRIVILEGES ON schooldb.* TO 'erpuser'@'localhost';
FLUSH PRIVILEGES;
```

### 2. Application Configuration
The application is configured to run on port 8081 and connect to the MySQL database. Configuration is in `src/main/resources/application.properties`.

### 3. Running the Application
```bash
# Navigate to the project directory
cd erp

# Clean and compile
mvn clean compile

# Run the application
mvn spring-boot:run
```

The application will start on `http://localhost:8081`

## API Endpoints

### Test Endpoints
- `GET /api/test/health` - Health check
- `GET /api/test/hello` - Simple hello message

### Student Management
- `POST /api/students` - Create a new student
- `GET /api/students` - Get all students
- `GET /api/students/{id}` - Get student by ID
- `PUT /api/students/{id}` - Update student
- `DELETE /api/students/{id}` - Delete student
- `GET /api/students/search?query={searchTerm}` - Search students

## Testing the API

### 1. Test Backend Health
```bash
curl http://localhost:8081/api/test/health
```

### 2. Test Student Creation
```bash
curl -X POST http://localhost:8081/api/students \
  -H "Content-Type: application/json" \
  -d '{
    "firstName": "John",
    "lastName": "Doe",
    "email": "john.doe@example.com",
    "phone": "1234567890",
    "dateOfBirth": "2005-05-15",
    "class": "10",
    "section": "A",
    "parentName": "Jane Doe",
    "parentPhone": "0987654321",
    "address": "123 Main St, City"
  }'
```

### 3. Get All Students
```bash
curl http://localhost:8081/api/students
```

## Frontend Integration
The frontend (academe-cloud-connect-main) is configured to connect to this backend at `http://localhost:8081/api`.

## Troubleshooting

### Common Issues
1. **Port already in use**: Change the port in `application.properties`
2. **Database connection failed**: Verify MySQL is running and credentials are correct
3. **CORS issues**: The backend is configured to allow requests from `http://localhost:5173`

### Logs
Check the console output for detailed error messages and SQL queries.

## Development
- The application uses Spring Boot 3.5.5
- JPA/Hibernate for database operations
- MySQL as the database
- CORS enabled for frontend development
