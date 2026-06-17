package org.example.EmpoyeeEntity;

import jakarta.persistence.*;
import lombok.Data;


@Data
@Table(name = "Employee")
@Entity
public class Employee {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;


    private String name;

    private String email;

    private String department;

    private Long salary;



}
