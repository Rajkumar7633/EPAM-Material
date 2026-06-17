package org.example.Service;


import org.example.Repository.EmployeeRepository;
import org.example.dto.EmployeeRequest;
import org.example.exception.ResourceNotFoundException;
import org.example.model.Employee;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class EmployeeService {

    @Autowired
    private EmployeeRepository employeeRepository;

    public List<Employee> findAll() {
        return employeeRepository.findAll();
    }

    public Page<Employee> findAll(Pageable pageable) {
        return employeeRepository.findAll(pageable);
    }

    public Optional<Employee> findById(Long id){
        return employeeRepository.findById(id);
    }

    public Employee create(EmployeeRequest req){
        Employee emp = new Employee();
        emp.setName(req.getName());
        emp.setEmail(req.getEmail());
        emp.setSalary(req.getSalary());
        emp.setDepartment(req.getDepartment());
        return employeeRepository.save(emp);
    }

    public Employee update(Long id, EmployeeRequest req){
        Employee emp = employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee", id));
        emp.setName(req.getName());
        emp.setEmail(req.getEmail());
        emp.setSalary(req.getSalary());
        emp.setDepartment(req.getDepartment());
        return employeeRepository.save(emp);
    }

    public void delete(Long id){
        if(!employeeRepository.existsById(id)){
            throw new ResourceNotFoundException("Employee", id);
        }
        employeeRepository.deleteById(id);
    }
}
