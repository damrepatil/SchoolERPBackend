package com.example.erp.controller;

import com.example.erp.model.AcademicClass;
import com.example.erp.model.TimetableEntry;
import com.example.erp.model.Subject;
import com.example.erp.model.Syllabus;
import com.example.erp.repository.AcademicClassRepository;
import com.example.erp.repository.TimetableEntryRepository;
import com.example.erp.repository.SubjectRepository;
import com.example.erp.repository.SyllabusRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.transaction.annotation.Transactional;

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
@RequestMapping("/api/academics")
public class AcademicController {

    private final AcademicClassRepository classRepository;
    private final TimetableEntryRepository timetableRepository;
    private final SubjectRepository subjectRepository;
    private final SyllabusRepository syllabusRepository;

    @Autowired
    public AcademicController(
            AcademicClassRepository classRepository,
            TimetableEntryRepository timetableRepository,
            SubjectRepository subjectRepository,
            SyllabusRepository syllabusRepository) {
        this.classRepository = classRepository;
        this.timetableRepository = timetableRepository;
        this.subjectRepository = subjectRepository;
        this.syllabusRepository = syllabusRepository;
    }

    // ========== CLASS ENDPOINTS ==========

    @PostMapping("/classes")
    public ResponseEntity<?> createClass(@RequestBody AcademicClass academicClass) {
        try {
            // Validation
            if (academicClass.getName() == null || academicClass.getName().trim().isEmpty()) {
                return ResponseEntity.badRequest().body("Class name is required");
            }

            // Check if class with same name already exists
            Optional<AcademicClass> existing = classRepository.findByName(academicClass.getName());
            if (existing.isPresent()) {
                return ResponseEntity.badRequest().body("Class with name " + academicClass.getName() + " already exists");
            }

            // Save timetable entries if provided
            if (academicClass.getTimetableEntries() != null && !academicClass.getTimetableEntries().isEmpty()) {
                for (TimetableEntry entry : academicClass.getTimetableEntries()) {
                    entry.setAcademicClass(academicClass);
                }
            }

            AcademicClass savedClass = classRepository.save(academicClass);
            return ResponseEntity.status(HttpStatus.CREATED).body(savedClass);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error creating class: " + e.getMessage());
        }
    }

    @GetMapping("/classes")
    public ResponseEntity<List<AcademicClass>> getAllClasses() {
        try {
            List<AcademicClass> classes = classRepository.findAll();
            return ResponseEntity.ok(classes);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/classes/{id}")
    public ResponseEntity<AcademicClass> getClassById(@PathVariable Long id) {
        try {
            Optional<AcademicClass> academicClass = classRepository.findById(id);
            return academicClass.map(ResponseEntity::ok)
                    .orElse(ResponseEntity.notFound().build());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PutMapping("/classes/{id}")
    public ResponseEntity<?> updateClass(@PathVariable Long id, @RequestBody AcademicClass academicClass) {
        try {
            if (!classRepository.existsById(id)) {
                return ResponseEntity.notFound().build();
            }
            academicClass.setId(id);

            // Update timetable entries
            if (academicClass.getTimetableEntries() != null) {
                // Delete existing entries
                timetableRepository.deleteByAcademicClassId(id);
                // Add new entries
                for (TimetableEntry entry : academicClass.getTimetableEntries()) {
                    entry.setAcademicClass(academicClass);
                }
            }

            AcademicClass updatedClass = classRepository.save(academicClass);
            return ResponseEntity.ok(updatedClass);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error updating class: " + e.getMessage());
        }
    }

    @DeleteMapping("/classes/{id}")
    public ResponseEntity<?> deleteClass(@PathVariable Long id) {
        try {
            if (!classRepository.existsById(id)) {
                return ResponseEntity.notFound().build();
            }
            // Timetable entries will be deleted automatically due to cascade
            classRepository.deleteById(id);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error deleting class: " + e.getMessage());
        }
    }

    // ========== TIMETABLE ENDPOINTS ==========

    @GetMapping("/classes/{classId}/timetable")
    public ResponseEntity<List<TimetableEntry>> getTimetableByClass(@PathVariable Long classId) {
        try {
            List<TimetableEntry> entries = timetableRepository.findByAcademicClassId(classId);
            return ResponseEntity.ok(entries);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PostMapping("/classes/{classId}/timetable")
    public ResponseEntity<?> addTimetableEntries(@PathVariable Long classId, @RequestBody List<TimetableEntry> entries) {
        try {
            Optional<AcademicClass> academicClass = classRepository.findById(classId);
            if (academicClass.isEmpty()) {
                return ResponseEntity.notFound().build();
            }

            AcademicClass classObj = academicClass.get();
            for (TimetableEntry entry : entries) {
                entry.setAcademicClass(classObj);
                timetableRepository.save(entry);
            }

            return ResponseEntity.status(HttpStatus.CREATED).body(entries);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error adding timetable entries: " + e.getMessage());
        }
    }

    @PutMapping("/timetable/{entryId}")
    public ResponseEntity<?> updateTimetableEntry(@PathVariable Long entryId, @RequestBody TimetableEntry entry) {
        try {
            Optional<TimetableEntry> existing = timetableRepository.findById(entryId);
            if (existing.isEmpty()) {
                return ResponseEntity.notFound().build();
            }

            entry.setId(entryId);
            TimetableEntry updated = timetableRepository.save(entry);
            return ResponseEntity.ok(updated);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error updating timetable entry: " + e.getMessage());
        }
    }

    @DeleteMapping("/timetable/{entryId}")
    public ResponseEntity<?> deleteTimetableEntry(@PathVariable Long entryId) {
        try {
            if (!timetableRepository.existsById(entryId)) {
                return ResponseEntity.notFound().build();
            }
            timetableRepository.deleteById(entryId);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error deleting timetable entry: " + e.getMessage());
        }
    }

    // ========== SUBJECT ENDPOINTS ==========

    @PostMapping("/subjects")
    public ResponseEntity<?> createSubject(@RequestBody Subject subject) {
        try {
            if (subject.getName() == null || subject.getName().trim().isEmpty()) {
                return ResponseEntity.badRequest().body("Subject name is required");
            }

            Subject savedSubject = subjectRepository.save(subject);
            return ResponseEntity.status(HttpStatus.CREATED).body(savedSubject);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error creating subject: " + e.getMessage());
        }
    }

    @GetMapping("/subjects")
    public ResponseEntity<List<Subject>> getAllSubjects() {
        try {
            List<Subject> subjects = subjectRepository.findAll();
            return ResponseEntity.ok(subjects);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/subjects/active")
    public ResponseEntity<List<Subject>> getActiveSubjects() {
        try {
            List<Subject> subjects = subjectRepository.findByIsActiveTrue();
            return ResponseEntity.ok(subjects);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/subjects/{id}")
    public ResponseEntity<Subject> getSubjectById(@PathVariable Long id) {
        try {
            Optional<Subject> subject = subjectRepository.findById(id);
            return subject.map(ResponseEntity::ok)
                    .orElse(ResponseEntity.notFound().build());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PutMapping("/subjects/{id}")
    public ResponseEntity<?> updateSubject(@PathVariable Long id, @RequestBody Subject subject) {
        try {
            if (!subjectRepository.existsById(id)) {
                return ResponseEntity.notFound().build();
            }
            subject.setId(id);
            Subject updatedSubject = subjectRepository.save(subject);
            return ResponseEntity.ok(updatedSubject);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error updating subject: " + e.getMessage());
        }
    }

    @DeleteMapping("/subjects/{id}")
    public ResponseEntity<?> deleteSubject(@PathVariable Long id) {
        try {
            if (!subjectRepository.existsById(id)) {
                return ResponseEntity.notFound().build();
            }
            subjectRepository.deleteById(id);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error deleting subject: " + e.getMessage());
        }
    }

    // ========== SYLLABUS ENDPOINTS ==========

    @GetMapping("/classes/{classId}/syllabus")
    public ResponseEntity<?> getSyllabusByClass(@PathVariable Long classId) {
        try {
            // Make sure the class exists first – return 404 instead of 500 if not
            if (!classRepository.existsById(classId)) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body("Academic class with id " + classId + " not found");
            }

            List<Syllabus> syllabusList = syllabusRepository.findByAcademicClassId(classId);
            return ResponseEntity.ok(syllabusList);
        } catch (Exception e) {
            // Return the error message so you can see it in the frontend / Network tab
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error fetching syllabus for class " + classId + ": " + e.getMessage());
        }
    }

    @CrossOrigin(
            origins = "*",
            allowedHeaders = {"*"},
            methods = {
                    RequestMethod.POST,
                    RequestMethod.OPTIONS
            },
            allowCredentials = "false"
    )
    @Transactional
    @PostMapping(value = "/classes/{classId}/syllabus", consumes = MediaType.MULTIPART_FORM_DATA_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> uploadSyllabus(
            @PathVariable Long classId,
            @RequestParam("title") String title,
            @RequestParam(value = "description", required = false) String description,
            @RequestParam(value = "subject", required = false) String subject,
            @RequestParam(value = "term", required = false) String term,
            @RequestParam("file") MultipartFile file
    ) {
        try {
            System.out.println("=== SYLLABUS UPLOAD REQUEST ===");
            System.out.println("Class ID: " + classId);
            System.out.println("Title: " + title);
            System.out.println("File name: " + (file != null ? file.getOriginalFilename() : "null"));
            System.out.println("File size: " + (file != null ? file.getSize() : "null"));
            
            Optional<AcademicClass> academicClassOptional = classRepository.findById(classId);
            if (academicClassOptional.isEmpty()) {
                System.out.println("ERROR: Class not found with ID: " + classId);
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .contentType(MediaType.APPLICATION_JSON)
                        .body("{\"error\":\"Class not found with id: " + classId + "\"}");
            }

            if (file == null || file.isEmpty()) {
                System.out.println("ERROR: File is empty or null");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .contentType(MediaType.APPLICATION_JSON)
                        .body("{\"error\":\"File is required\"}");
            }

            // Validate file size (50MB limit)
            long maxFileSize = 50 * 1024 * 1024; // 50MB in bytes
            if (file.getSize() > maxFileSize) {
                System.out.println("ERROR: File size exceeds limit. Size: " + file.getSize());
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .contentType(MediaType.APPLICATION_JSON)
                        .body("{\"error\":\"File size exceeds maximum limit of 50MB\"}");
            }

            System.out.println("Creating syllabus object...");
            Syllabus syllabus = new Syllabus();
            syllabus.setAcademicClass(academicClassOptional.get());
            syllabus.setTitle(title != null ? title.trim() : null);
            syllabus.setDescription(description != null ? description.trim() : null);
            syllabus.setSubject(subject != null ? subject.trim() : null);
            syllabus.setTerm(term != null ? term.trim() : null);
            syllabus.setFileName(file.getOriginalFilename());
            syllabus.setFileType(file.getContentType());
            syllabus.setFileSize(file.getSize());
            
            System.out.println("Reading file bytes...");
            byte[] fileBytes = file.getBytes();
            System.out.println("File bytes read: " + fileBytes.length + " bytes");
            syllabus.setFileData(fileBytes);

            System.out.println("Saving syllabus to database...");
            Syllabus saved = syllabusRepository.save(syllabus);
            System.out.println("Syllabus saved successfully with ID: " + saved.getId());
            
            return ResponseEntity.status(HttpStatus.CREATED)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(saved);
        } catch (Exception e) {
            System.err.println("=== EXCEPTION IN SYLLABUS UPLOAD ===");
            e.printStackTrace(); // Log the full stack trace for debugging
            System.err.println("Exception type: " + e.getClass().getName());
            System.err.println("Exception message: " + e.getMessage());
            if (e.getCause() != null) {
                System.err.println("Cause: " + e.getCause().getClass().getName());
                System.err.println("Cause message: " + e.getCause().getMessage());
                e.getCause().printStackTrace();
            }
            
            String errorMessage = e.getMessage() != null ? e.getMessage() : "Unknown error";
            if (e.getCause() != null && e.getCause().getMessage() != null) {
                errorMessage += " - Cause: " + e.getCause().getMessage();
            }
            
            // Return JSON error response
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body("{\"error\":\"Error uploading syllabus: " + errorMessage.replace("\"", "\\\"") + "\"}");
        }
    }

    @DeleteMapping("/syllabus/{syllabusId}")
    public ResponseEntity<?> deleteSyllabus(@PathVariable Long syllabusId) {
        try {
            if (!syllabusRepository.existsById(syllabusId)) {
                return ResponseEntity.notFound().build();
            }
            syllabusRepository.deleteById(syllabusId);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error deleting syllabus: " + e.getMessage());
        }
    }

    @GetMapping("/syllabus/{syllabusId}/download")
    public ResponseEntity<?> downloadSyllabus(@PathVariable Long syllabusId) {
        try {
            Optional<Syllabus> syllabusOptional = syllabusRepository.findById(syllabusId);
            if (syllabusOptional.isEmpty()) {
                return ResponseEntity.notFound().build();
            }

            Syllabus syllabus = syllabusOptional.get();
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + (syllabus.getFileName() != null ? syllabus.getFileName() : "syllabus") + "\"")
                    .contentType(MediaType.parseMediaType(
                            syllabus.getFileType() != null ? syllabus.getFileType() : MediaType.APPLICATION_OCTET_STREAM_VALUE))
                    .body(syllabus.getFileData());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error downloading syllabus: " + e.getMessage());
        }
    }
}

