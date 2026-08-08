package com.example.employeemanagement.repository;


import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.example.employeemanagement.model.Employee;
import org.springframework.stereotype.Repository;

@Repository
public interface EmployeeRepository extends JpaRepository<Employee, Long> {

    public Optional<Employee> findById(Long employee_id); 

    @Query(value = """
        SELECT 'AA' || LPAD(nextval('sampledb.employee_code_seq')::text, 2, '0')
        """, nativeQuery = true)
    String nextEmployeeCode();

    boolean existsByEmail(String email);

    boolean existsByPhone(String phone);

    boolean existsByEmailAndEmployeeIdNot(String email, Long employeeId);

    boolean existsByPhoneAndEmployeeIdNot(String phone, Long employeeId);

    Optional<Employee> findByEmployeeIdAndStatusTrue(Long employeeId);
}
