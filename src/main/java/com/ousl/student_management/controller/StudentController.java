package com.ousl.student_management.controller;

import com.ousl.student_management.dto.StudentRequest;
import com.ousl.student_management.entity.Student;
import com.ousl.student_management.repository.StudentRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/students")
public class StudentController {

    private final StudentRepository repository;

    public StudentController(StudentRepository repository) {
        this.repository = repository;
    }

    // GET - Retrieve all students
    @GetMapping
    public List<Student> getAllStudents() {
        return repository.findAll();
    }

    // GET - Retrieve a student by ID
    @GetMapping("/{id}")
    public ResponseEntity<Student> getStudentById(
            @PathVariable Long id) {

        return repository.findById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() ->
                        ResponseEntity.notFound().build());
    }

    // POST - Create a student
    @PostMapping
    public ResponseEntity<Student> createStudent(
            @Valid @RequestBody StudentRequest request) {

        Student newStudent = new Student(
                request.getName(),
                request.getCourse()
        );

        newStudent.setAddress(request.getAddress());

        Student savedStudent = repository.save(newStudent);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(savedStudent);
    }

    // PUT - Update a student
    @PutMapping("/{id}")
    public ResponseEntity<Student> updateStudent(
            @PathVariable Long id,
            @Valid @RequestBody StudentRequest request) {

        return repository.findById(id)
                .map(existingStudent -> {

                    existingStudent.setName(request.getName());
                    existingStudent.setCourse(request.getCourse());
                    existingStudent.setAddress(request.getAddress());

                    Student updatedStudent =
                            repository.save(existingStudent);

                    return ResponseEntity.ok(updatedStudent);
                })
                .orElseGet(() ->
                        ResponseEntity.notFound().build());
    }

    // DELETE - Delete a student
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteStudent(
            @PathVariable Long id) {

        if (!repository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        repository.deleteById(id);

        return ResponseEntity.noContent().build();
    }
}