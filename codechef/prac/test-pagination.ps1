Write-Host "=== Pagination & Sorting Tests ===" -ForegroundColor Cyan
Write-Host ""

$baseUrl = "http://localhost:8080/api/employees"

Write-Host "Setting up test data..." -ForegroundColor Yellow
$testEmployees = @(
    @{ name="Alice Johnson"; email="alice@test.com"; department="IT"; salary=75000 },
    @{ name="Bob Smith"; email="bob@test.com"; department="HR"; salary=65000 },
    @{ name="Charlie Brown"; email="charlie@test.com"; department="Engineering"; salary=95000 },
    @{ name="Diana Prince"; email="diana@test.com"; department="Marketing"; salary=70000 },
    @{ name="Eve Davis"; email="eve@test.com"; department="IT"; salary=80000 },
    @{ name="Frank Miller"; email="frank@test.com"; department="Sales"; salary=60000 },
    @{ name="Grace Lee"; email="grace@test.com"; department="IT"; salary=85000 },
    @{ name="Henry Wilson"; email="henry@test.com"; department="HR"; salary=72000 }
)

foreach ($emp in $testEmployees) {
    try {
        $json = $emp | ConvertTo-Json
        Invoke-RestMethod -Uri $baseUrl -Method POST -Body $json -ContentType "application/json" -ErrorAction SilentlyContinue | Out-Null
    } catch {
        # Employee might already exist
    }
}
Write-Host "Test data ready`n" -ForegroundColor Green

Write-Host "=== PAGINATION TESTS ===" -ForegroundColor Cyan

Write-Host "`n1. Get first page (3 items per page):" -ForegroundColor Yellow
$page1 = Invoke-RestMethod -Uri "$baseUrl`?page=0&size=3" -Method GET
Write-Host "  Total Elements: $($page1.totalElements)" -ForegroundColor White
Write-Host "  Total Pages: $($page1.totalPages)" -ForegroundColor White
Write-Host "  Current Page: $($page1.number)" -ForegroundColor White
Write-Host "  Items on this page: $($page1.content.Count)" -ForegroundColor White
$page1.content | Format-Table id, name, department, salary -AutoSize

Write-Host "`n2. Get second page (3 items per page):" -ForegroundColor Yellow
$page2 = Invoke-RestMethod -Uri "$baseUrl`?page=1&size=3" -Method GET
Write-Host "  Current Page: $($page2.number)" -ForegroundColor White
$page2.content | Format-Table id, name, department, salary -AutoSize

Write-Host "`n3. Get third page (3 items per page):" -ForegroundColor Yellow
$page3 = Invoke-RestMethod -Uri "$baseUrl`?page=2&size=3" -Method GET
Write-Host "  Current Page: $($page3.number)" -ForegroundColor White
$page3.content | Format-Table id, name, department, salary -AutoSize

Write-Host "`n4. Large page size (show all):" -ForegroundColor Yellow
$pageAll = Invoke-RestMethod -Uri "$baseUrl`?page=0&size=100" -Method GET
Write-Host "  Total Elements: $($pageAll.totalElements)" -ForegroundColor White
Write-Host "  Showing all employees:" -ForegroundColor White
$pageAll.content | Format-Table id, name, department, salary -AutoSize

Write-Host "=== SORTING TESTS ===" -ForegroundColor Cyan

Write-Host "`n5. Sort by salary (ascending):" -ForegroundColor Yellow
$sortSalaryAsc = Invoke-RestMethod -Uri "$baseUrl`?sortBy=salary&direction=asc&size=100" -Method GET
$sortSalaryAsc.content | Format-Table id, name, department, salary -AutoSize

Write-Host "`n6. Sort by salary (descending):" -ForegroundColor Yellow
$sortSalaryDesc = Invoke-RestMethod -Uri "$baseUrl`?sortBy=salary&direction=desc&size=100" -Method GET
$sortSalaryDesc.content | Format-Table id, name, department, salary -AutoSize

Write-Host "`n7. Sort by name (ascending):" -ForegroundColor Yellow
$sortNameAsc = Invoke-RestMethod -Uri "$baseUrl`?sortBy=name&direction=asc&size=100" -Method GET
$sortNameAsc.content | Format-Table id, name, department, salary -AutoSize

Write-Host "`n8. Sort by department (ascending):" -ForegroundColor Yellow
$sortDeptAsc = Invoke-RestMethod -Uri "$baseUrl`?sortBy=department&direction=asc&size=100" -Method GET
$sortDeptAsc.content | Format-Table id, name, department, salary -AutoSize

Write-Host "=== COMBINED TESTS ===" -ForegroundColor Cyan

Write-Host "`n9. Pagination + Sorting (page 0, size 3, sort by salary desc):" -ForegroundColor Yellow
$combined = Invoke-RestMethod -Uri "$baseUrl`?page=0&size=3&sortBy=salary&direction=desc" -Method GET
Write-Host "  Showing top 3 highest salaries:" -ForegroundColor White
$combined.content | Format-Table id, name, department, salary -AutoSize

Write-Host "`n10. Default parameters (no query params):" -ForegroundColor Yellow
$default = Invoke-RestMethod -Uri $baseUrl -Method GET
Write-Host "  Default Page: $($default.number), Size: $($default.size), Sort: id asc" -ForegroundColor White
Write-Host "  Total: $($default.totalElements), Pages: $($default.totalPages)" -ForegroundColor White

Write-Host "`n=== PAGINATION INFO STRUCTURE ===" -ForegroundColor Cyan
Write-Host "Response includes:" -ForegroundColor Yellow
Write-Host "  - content: Array of employee objects" -ForegroundColor White
Write-Host "  - totalElements: Total number of employees" -ForegroundColor White
Write-Host "  - totalPages: Total number of pages" -ForegroundColor White
Write-Host "  - number: Current page number (0-indexed)" -ForegroundColor White
Write-Host "  - size: Items per page" -ForegroundColor White
Write-Host "  - first: Is this the first page?" -ForegroundColor White
Write-Host "  - last: Is this the last page?" -ForegroundColor White
Write-Host "  - numberOfElements: Items on current page" -ForegroundColor White

Write-Host "`n=== All Pagination Tests Completed ===" -ForegroundColor Cyan

