package org.example.Repository;

import org.example.model.Employee;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

//

public interface EmployeeRepository extends JpaRepository<Employee, Long> {
    List<Employee> findByDepartment(String department);
    Optional<Employee> findByEmail(String email);
    boolean existsByEmail(String email);
    List<Employee> findBySalaryGreaterThan(BigDecimal amount);

    // For pagination and sorting, we can use the built-in methods from JpaRepository
    Page<Employee> findByDepartment(String department, Pageable pageable);

}
