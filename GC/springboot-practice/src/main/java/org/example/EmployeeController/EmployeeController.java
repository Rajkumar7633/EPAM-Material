package org.example.EmployeeController;


import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.example.EmployeeDTO.EmployeeRequestDTO;
import org.example.EmployeeRepository.EmployeeRepository;
import org.example.EmployeeService.EmployeeService;
import org.example.EmpoyeeEntity.Employee;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/controller")
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class EmployeeController {

     EmployeeService employeeService;

    public Employee createEmployee(@RequestBody @Valid EmployeeRequestDTO dto){
        return employeeService.createEmployee(dto);
    }

    public Employee getEmployee(@PathVariable long id){

        return employeeService.getEmployee(id);

    }

    public List<Employee> getByDepartment(@PathVariable String department){
        return employeeService.getEmployeeByDepartment(department);
    }
}
