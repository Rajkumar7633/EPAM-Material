package org.example.Controller;


import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.example.Service.EmployeeService;
import org.example.dto.EmployeeRequest;
import org.example.exception.ResourceNotFoundException;
import org.example.model.Employee;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@RestController
@RequestMapping("api/employees")
@Tag(name = "Employee Management", description = "APIs for managing employee records with full CRUD operations, pagination, and sorting")
public class EmployeeController {

    @Autowired
    private EmployeeService service;

    @Operation(
        summary = "Get all employees with pagination and sorting",
        description = "Returns a paginated and sorted list of all employees. Supports sorting by multiple fields and custom page sizes."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Successfully retrieved list", 
            content = @Content(schema = @Schema(implementation = Page.class))),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping
    public ResponseEntity<Page<Employee>> getAll(
            @Parameter(description = "Page number (0-indexed)", example = "0")
            @RequestParam(defaultValue = "0") int page,
            
            @Parameter(description = "Number of items per page", example = "10")
            @RequestParam(defaultValue = "10") int size,
            
            @Parameter(description = "Field to sort by", example = "name")
            @RequestParam(defaultValue = "id") String sortBy,
            
            @Parameter(description = "Sort direction (asc or desc)", example = "asc")
            @RequestParam(defaultValue = "asc") String direction){
        Sort sort = direction.equalsIgnoreCase("asc") ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<Employee> result = service.findAll(pageable);
        return ResponseEntity.ok(result);
    }

    @Operation(
        summary = "Get employee by ID",
        description = "Returns a single employee by their unique identifier"
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Employee found",
            content = @Content(schema = @Schema(implementation = Employee.class))),
        @ApiResponse(responseCode = "404", description = "Employee not found"),
        @ApiResponse(responseCode = "400", description = "Invalid ID supplied")
    })
    @GetMapping("/{id}")
    public ResponseEntity<Employee> getOne(
            @Parameter(description = "Employee ID", required = true, example = "1")
            @PathVariable Long id){
    return service.findById(id)
            .map(ResponseEntity::ok)
            .orElseThrow(() -> new ResourceNotFoundException("Employee", id));
    }

    @Operation(
        summary = "Create a new employee",
        description = "Creates a new employee record. Email must be unique. All required fields must be provided."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Employee created successfully",
            content = @Content(schema = @Schema(implementation = Employee.class))),
        @ApiResponse(responseCode = "400", description = "Validation error - check request body"),
        @ApiResponse(responseCode = "409", description = "Email already exists")
    })
    @PostMapping
    public ResponseEntity<Employee> create(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                description = "Employee object to be created",
                required = true,
                content = @Content(schema = @Schema(implementation = EmployeeRequest.class)))
            @Valid @RequestBody EmployeeRequest req){
        Employee created = service.create(req);
        URI uri = URI.create("api/v1/employees/" + created.getId());
        return ResponseEntity.created(uri).body(created);
    }

    @Operation(
        summary = "Update an existing employee",
        description = "Updates employee information. All fields in the request body will be updated."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Employee updated successfully",
            content = @Content(schema = @Schema(implementation = Employee.class))),
        @ApiResponse(responseCode = "404", description = "Employee not found"),
        @ApiResponse(responseCode = "400", description = "Validation error")
    })
    @PutMapping("/{id}")
    public ResponseEntity<Employee> update(
            @Parameter(description = "Employee ID", required = true, example = "1")
            @PathVariable Long id,
            
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                description = "Updated employee data",
                required = true)
            @Valid @RequestBody EmployeeRequest req){
        return ResponseEntity.ok(service.update(id,req));
    }

    @Operation(
        summary = "Delete an employee",
        description = "Permanently deletes an employee record by ID"
    )
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Employee deleted successfully"),
        @ApiResponse(responseCode = "404", description = "Employee not found")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @Parameter(description = "Employee ID to delete", required = true, example = "1")
            @PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }


}
