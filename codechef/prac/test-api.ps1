Write-Host "=== Employee Management System API Tests ===" -ForegroundColor Cyan
Write-Host ""

$baseUrl = "http://localhost:8080/api/employees"

Write-Host "1. Testing GET all employees (should be empty or have existing data)..." -ForegroundColor Yellow
try {
    $employees = Invoke-RestMethod -Uri $baseUrl -Method GET
    Write-Host "SUCCESS: Retrieved $($employees.Count) employee(s)" -ForegroundColor Green
    $employees | Format-Table -AutoSize
} catch {
    Write-Host "FAILED: $($_.Exception.Message)" -ForegroundColor Red
}

Write-Host "`n2. Testing POST - Creating employee 'John Doe'..." -ForegroundColor Yellow
$employee1 = @{
    name = "John Doe"
    email = "john.doe@company.com"
    department = "IT"
    salary = 75000.00
} | ConvertTo-Json

try {
    $created = Invoke-RestMethod -Uri $baseUrl -Method POST -Body $employee1 -ContentType "application/json"
    Write-Host "SUCCESS: Created employee with ID: $($created.id)" -ForegroundColor Green
    $created | Format-List
    $employeeId = $created.id
} catch {
    Write-Host "FAILED: $($_.Exception.Message)" -ForegroundColor Red
}

Write-Host "`n3. Testing POST - Creating employee 'Alice Smith'..." -ForegroundColor Yellow
$employee2 = @{
    name = "Alice Smith"
    email = "alice.smith@company.com"
    department = "HR"
    salary = 65000.00
} | ConvertTo-Json

try {
    $created2 = Invoke-RestMethod -Uri $baseUrl -Method POST -Body $employee2 -ContentType "application/json"
    Write-Host "SUCCESS: Created employee with ID: $($created2.id)" -ForegroundColor Green
    $created2 | Format-List
} catch {
    Write-Host "FAILED: $($_.Exception.Message)" -ForegroundColor Red
}

Write-Host "`n4. Testing GET - Retrieving all employees..." -ForegroundColor Yellow
try {
    $allEmployees = Invoke-RestMethod -Uri $baseUrl -Method GET
    Write-Host "SUCCESS: Retrieved $($allEmployees.Count) employee(s)" -ForegroundColor Green
    $allEmployees | Format-Table -AutoSize
} catch {
    Write-Host "FAILED: $($_.Exception.Message)" -ForegroundColor Red
}

Write-Host "`n5. Testing GET by ID - Retrieving employee by ID..." -ForegroundColor Yellow
if ($employeeId) {
    try {
        $employee = Invoke-RestMethod -Uri "$baseUrl/$employeeId" -Method GET
        Write-Host "SUCCESS: Retrieved employee ID $employeeId" -ForegroundColor Green
        $employee | Format-List
    } catch {
        Write-Host "FAILED: $($_.Exception.Message)" -ForegroundColor Red
    }
}

Write-Host "`n6. Testing PUT - Updating employee..." -ForegroundColor Yellow
if ($employeeId) {
    $updateData = @{
        name = "John Doe Updated"
        email = "john.doe@company.com"
        department = "Engineering"
        salary = 85000.00
    } | ConvertTo-Json

    try {
        $updated = Invoke-RestMethod -Uri "$baseUrl/$employeeId" -Method PUT -Body $updateData -ContentType "application/json"
        Write-Host "SUCCESS: Updated employee ID $employeeId" -ForegroundColor Green
        $updated | Format-List
    } catch {
        Write-Host "FAILED: $($_.Exception.Message)" -ForegroundColor Red
    }
}

Write-Host "`n7. Testing validation - Creating employee with invalid data..." -ForegroundColor Yellow
$invalidEmployee = @{
    name = ""
    email = "invalid-email"
    department = ""
    salary = -1000
} | ConvertTo-Json

try {
    Invoke-RestMethod -Uri $baseUrl -Method POST -Body $invalidEmployee -ContentType "application/json"
    Write-Host "FAILED: Should have returned validation error" -ForegroundColor Red
} catch {
    if ($_.Exception.Response.StatusCode.value__ -eq 400) {
        Write-Host "SUCCESS: Validation error properly returned (HTTP 400)" -ForegroundColor Green
    } else {
        Write-Host "FAILED: Expected HTTP 400, got $($_.Exception.Response.StatusCode.value__)" -ForegroundColor Red
    }
}

Write-Host "`n8. Testing GET by ID - Non-existent employee..." -ForegroundColor Yellow
try {
    Invoke-RestMethod -Uri "$baseUrl/99999" -Method GET
    Write-Host "FAILED: Should have returned 404" -ForegroundColor Red
} catch {
    if ($_.Exception.Response.StatusCode.value__ -eq 404) {
        Write-Host "SUCCESS: Properly returned 404 for non-existent employee" -ForegroundColor Green
    } else {
        Write-Host "FAILED: Expected HTTP 404, got $($_.Exception.Response.StatusCode.value__)" -ForegroundColor Red
    }
}

Write-Host "`n9. Testing DELETE - Deleting an employee..." -ForegroundColor Yellow
if ($employeeId) {
    try {
        Invoke-RestMethod -Uri "$baseUrl/$employeeId" -Method DELETE
        Write-Host "SUCCESS: Deleted employee ID $employeeId" -ForegroundColor Green
    } catch {
        Write-Host "FAILED: $($_.Exception.Message)" -ForegroundColor Red
    }
}

Write-Host "`n10. Verifying deletion - Retrieving deleted employee..." -ForegroundColor Yellow
if ($employeeId) {
    try {
        Invoke-RestMethod -Uri "$baseUrl/$employeeId" -Method GET
        Write-Host "FAILED: Employee should have been deleted" -ForegroundColor Red
    } catch {
        if ($_.Exception.Response.StatusCode.value__ -eq 404) {
            Write-Host "SUCCESS: Employee properly deleted (returns 404)" -ForegroundColor Green
        } else {
            Write-Host "FAILED: Expected HTTP 404" -ForegroundColor Red
        }
    }
}

Write-Host "`n11. Final state - All remaining employees..." -ForegroundColor Yellow
try {
    $final = Invoke-RestMethod -Uri $baseUrl -Method GET
    Write-Host "SUCCESS: Final employee count: $($final.Count)" -ForegroundColor Green
    $final | Format-Table -AutoSize
} catch {
    Write-Host "FAILED: $($_.Exception.Message)" -ForegroundColor Red
}

Write-Host "`n=== All Tests Completed ===" -ForegroundColor Cyan

