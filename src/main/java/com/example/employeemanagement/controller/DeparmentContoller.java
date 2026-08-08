package com.example.employeemanagement.controller;

import com.example.employeemanagement.model.Department;
import com.example.employeemanagement.repository.DeparmentRepository;
import java.util.List;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
@Slf4j
public class DeparmentContoller {

    private final DeparmentRepository deparmentRepository;

    DeparmentContoller(DeparmentRepository deparmentRepository) {
        this.deparmentRepository = deparmentRepository;
    }

    @PostMapping("/add/department")
    public ResponseEntity<?> createDepartment(@RequestBody Department department) {
        Department savedDepartment = deparmentRepository.save(department);
        log.info("Department created successfully. id: {}", savedDepartment.getDepartmentId());
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                "message", "Department created successfully",
                "data", savedDepartment));
    }

    @GetMapping("/departments")
    public ResponseEntity<?> getAllDepartments() {
        List<Department> departments = deparmentRepository.findAll();
        return ResponseEntity.ok(Map.of(
                "message", "Departments fetched successfully",
                "data", departments));
    }

    @GetMapping("/departments/{id}")
    public ResponseEntity<?> getDepartmentById(@PathVariable Long id) {
        return deparmentRepository.findById(id)
                .<ResponseEntity<?>>map(department -> ResponseEntity.ok(Map.of(
                        "message", "Department fetched successfully",
                        "data", department)))
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of(
                        "message", "Department not found",
                        "data", id)));
    }

    @PutMapping("/update/department/{id}")
    public ResponseEntity<?> updateDepartment(@PathVariable Long id, @RequestBody Department request) {
        return deparmentRepository.findById(id)
                .<ResponseEntity<?>>map(department -> {
                    department.setDepartmentName(request.getDepartmentName());
                    department.setLocation(request.getLocation());
                    Department savedDepartment = deparmentRepository.save(department);
                    log.info("Department updated successfully. id: {}", id);
                    return ResponseEntity.ok(Map.of(
                            "message", "Department updated successfully",
                            "data", savedDepartment));
                })
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of(
                        "message", "Department not found",
                        "data", id)));
    }

    @DeleteMapping("/delete/department/{id}")
    public ResponseEntity<?> deleteDepartment(@PathVariable Long id) {
        if (!deparmentRepository.existsById(id)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of(
                    "message", "Department not found",
                    "data", id));
        }

        deparmentRepository.deleteById(id);
        log.info("Department deleted successfully. id: {}", id);
        return ResponseEntity.ok(Map.of(
                "message", "Department deleted successfully",
                "data", id));
    }
}
