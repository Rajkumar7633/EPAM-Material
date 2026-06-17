package org.example.EmployeeService;

import org.example.EmployeeDTO.EmployeeRequestDTO;
import org.example.EmployeeRepository.EmployeeRepository;
import org.example.EmpoyeeEntity.Employee;

import java.util.List;

public class EmployeeService {

    private EmployeeRepository employeeRepository;

    public Employee createEmployee(EmployeeRequestDTO dto){
        Employee employee = new Employee();

        employee.setName(dto.getName());
        employee.setEmail(dto.getEmail());
        employee.setDepartment(dto.getDepartment());
        employee.setSalary(dto.getSalary());

        return employeeRepository.save(employee);
    }

    public Employee getEmployee(Long id){
        return employeeRepository.findById(id).orElseThrow(() ->
                new RuntimeException("Employee Not Found"));
    }

    public List<Employee> getEmployeeByDepartment(String department){
        return employeeRepository.findByDepartment(department);
    }

}
