package org.example.EmployeeDTO;


import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;

public class EmployeeRequestDTO {

    @NotNull()
    private String name;
    @Email
    private String email;

    private String department;
    private double salary;
}
