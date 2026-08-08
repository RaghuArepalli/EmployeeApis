package com.example.employeemanagement.model;


import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import lombok.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "employee", schema = "sampledb")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Employee {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "employee_id")
    private Long employeeId;

    @NotBlank(message = "First Name is required")
    @Size(min = 3, max = 30, message = "First Name should be between 3 and 30 characters")
    @Column(name = "first_name")
    private String firstName;

    @NotBlank(message = "Last Name is required")
    @Column(name = "last_name")
    private String lastName;

    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    @Column(name = "email")
    private String email;

    @NotBlank(message = "Phone Number is required")
    @Pattern(
        regexp = "^[6-9][0-9]{9}$",
        message = "Invalid phone number"
    )
    @Column(name = "phone")
    private String phone;

    @NotBlank(message = "Salary is required")
    @Column(name = "salary")
    private String salary;

    @NotBlank(message = "Hire Date is required")
    @Column(name = "hire_date")
    private String hireDate;


    @Column(name = "status")
    private Boolean status;

    @Column(name = "employee_code", nullable = false, unique = true, updatable = false)
    private String employeeCode;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "department_id")
    private Department department;
}
