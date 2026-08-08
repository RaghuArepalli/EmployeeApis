package com.example.employeemanagement.controller;

import com.example.employeemanagement.repository.DeparmentRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.example.employeemanagement.repository.EmployeeRepository;
import com.example.employeemanagement.exception.EmployeeException;

import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;

import com.example.employeemanagement.model.Department;
import com.example.employeemanagement.model.Employee;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import org.springframework.web.bind.annotation.PutMapping;

@RestController
@RequestMapping("/api/v1")
@Slf4j
public class EmployeeController {

    private final DeparmentRepository deparmentRepository;
    private final EmployeeRepository employeeRepository;

    EmployeeController(EmployeeRepository employeeRepository, DeparmentRepository deparmentRepository) {
        this.employeeRepository = employeeRepository;
        this.deparmentRepository = deparmentRepository;
    }

    @PostMapping("/add/employee")
    public ResponseEntity<?> createEmployee(@Valid @RequestBody Employee employee) {
        String email = employee.getEmail();
        Long departmentId = employee.getDepartment().getDepartmentId();
        log.info("Creating employee with email: {}", email);
        try {
            Department department = deparmentRepository.findByDepartmentId(departmentId);
            if (department == null) {
                throw new EmployeeException("Please select valid departmentId");
            }
            // PostgreSQL sequences do not roll back. Check duplicates before asking
            // the sequence for an employee code to avoid consuming a code needlessly.
            if (employeeRepository.existsByEmail(email)
                    || employeeRepository.existsByPhone(employee.getPhone())) {
                log.warn("Employee creation rejected because the email or phone already exists. email: {}", email);
                throw new EmployeeException("An employee with the same email or phone already exists.");
            }

            employee.setEmployeeCode(employeeRepository.nextEmployeeCode());
            Employee savedEmployee = employeeRepository.save(employee);
            log.info("Employee created successfully. id: {}, email: {}", savedEmployee.getEmployeeId(), email);
            return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                    "message", "Employee created successfully",
                    "data", savedEmployee.getEmployeeCode()));
        } catch (DataIntegrityViolationException ex) {
            log.warn("Employee creation rejected because the email or phone already exists. email: {}", email);
            throw new EmployeeException("An employee with the same email or phone already exists.");
        } catch (EmployeeException ex) {
            throw ex;
        } catch (Exception ex) {
            log.error("Failed to create employee. email: {}", email, ex);
            throw new EmployeeException("Unable to create employee. Please try again later.");
        }
    }

    @GetMapping("/employees/{id}")
    public ResponseEntity<?> getEmployeeById(@PathVariable Long id) {
        log.info("Fetching employee details for ID: {}", id);
        Optional<Employee> employee = employeeRepository.findById(id);
        Map<String, Object> response = new HashMap<>();
        if (employee.isPresent()) {
            log.info("Employee details fetched successfully for ID: {}", id);
            response.put("message", "Employee fetched successfully");
            response.put("data", employee.get());
            return ResponseEntity.ok(response);
        } else {
            log.error("Employee not found for ID: {}", id);
            response.put("message", "Employee not found");
            response.put("data", null);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }
    }

    @PutMapping("/update/employee/{id}")
    public ResponseEntity<?> updateEmployee(@PathVariable Long id, @Valid @RequestBody Employee request) {
        Employee employee = employeeRepository.findByEmployeeIdAndStatusTrue(id).orElse(null);
        if (employee == null) {
            log.error("Employee not found for ID: {}", id);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of(
                    "message", "Employee not found",
                    "data", id));
        }

        String email = request.getEmail();
        log.info("Updating employee. id: {}, email: {}", id, email);
        try {
            if (request.getDepartment() == null || request.getDepartment().getDepartmentId() == null) {
                throw new EmployeeException("Please select a valid departmentId.");
            }

            Department department = deparmentRepository.findById(request.getDepartment().getDepartmentId())
                    .orElseThrow(() -> new EmployeeException("Please select a valid departmentId."));

            if (employeeRepository.existsByEmailAndEmployeeIdNot(email, id)
                    || employeeRepository.existsByPhoneAndEmployeeIdNot(request.getPhone(), id)) {
                log.warn("Employee update rejected because the email or phone already exists. id: {}, email: {}", id, email);
                throw new EmployeeException("An employee with the same email or phone already exists.");
            }

            employee.setFirstName(request.getFirstName());
            employee.setLastName(request.getLastName());
            employee.setEmail(email);
            employee.setPhone(request.getPhone());
            employee.setSalary(request.getSalary());
            employee.setHireDate(request.getHireDate());
            employee.setStatus(request.getStatus());
            employee.setDepartment(department);

            Employee savedEmployee = employeeRepository.save(employee);
            log.info("Employee updated successfully. id: {}, email: {}", id, email);
            return ResponseEntity.ok(Map.of(
                    "message", "Employee updated successfully",
                    "data", savedEmployee));
        } catch (DataIntegrityViolationException ex) {
            log.warn("Employee update rejected because the email or phone already exists. id: {}, email: {}", id, email);
            throw new EmployeeException("An employee with the same email or phone already exists.");
        } catch (EmployeeException ex) {
            throw ex;
        } catch (Exception ex) {
            log.error("Failed to update employee. id: {}, email: {}", id, email, ex);
            throw new EmployeeException("Unable to update employee. Please try again later.");
        }

    }

    @DeleteMapping("/delete/employee/{id}")
    public ResponseEntity<?> deleteEmployee(@PathVariable Long id) {
        Employee employee = employeeRepository.findByEmployeeIdAndStatusTrue(id).orElse(null);
        if (employee == null) {
            log.error("Employee not found for ID: {}", id);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of(
                    "message", "Employee not found",
                    "data", id));
            }else{
                employee.setStatus(false);
                return ResponseEntity.status(HttpStatus.OK).body(Map.of(
                    "message", "Employee deleted sucessfully",
                    "data", id));

            }



    }


}
