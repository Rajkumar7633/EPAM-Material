# Pagination & Sorting Guide

## Overview

The Employee Management API supports **pagination** and **sorting** for the GET all employees endpoint.

## Endpoint

```
GET /api/employees
```

## Query Parameters

| Parameter | Type | Default | Description |
|-----------|------|---------|-------------|
| `page` | int | 0 | Page number (0-indexed) |
| `size` | int | 10 | Number of items per page |
| `sortBy` | string | id | Field to sort by (id, name, email, department, salary) |
| `direction` | string | asc | Sort direction (`asc` or `desc`) |

## Response Structure

The paginated response includes:

```json
{
  "content": [...],           // Array of employee objects
  "totalElements": 50,        // Total number of employees
  "totalPages": 5,            // Total number of pages
  "number": 0,                // Current page number (0-indexed)
  "size": 10,                 // Items per page
  "first": true,              // Is this the first page?
  "last": false,              // Is this the last page?
  "numberOfElements": 10,     // Items on current page
  "empty": false              // Is the page empty?
}
```

## Examples

### 1. Get First Page (Default)

**Request:**
```
GET /api/employees
```

**PowerShell:**
```powershell
Invoke-RestMethod -Uri "http://localhost:8080/api/employees" -Method GET
```

**Response:** First 10 employees, sorted by ID ascending

---

### 2. Get Specific Page

**Request:**
```
GET /api/employees?page=2&size=5
```

**PowerShell:**
```powershell
Invoke-RestMethod -Uri "http://localhost:8080/api/employees?page=2&size=5" -Method GET
```

**Response:** 5 employees from page 3 (0-indexed, so page=2 is the 3rd page)

---

### 3. Sort by Salary (Ascending)

**Request:**
```
GET /api/employees?sortBy=salary&direction=asc
```

**PowerShell:**
```powershell
$result = Invoke-RestMethod -Uri "http://localhost:8080/api/employees?sortBy=salary&direction=asc" -Method GET
$result.content | Format-Table name, salary
```

**Response:** Employees sorted by salary from lowest to highest

---

### 4. Sort by Salary (Descending)

**Request:**
```
GET /api/employees?sortBy=salary&direction=desc
```

**PowerShell:**
```powershell
$result = Invoke-RestMethod -Uri "http://localhost:8080/api/employees?sortBy=salary&direction=desc" -Method GET
$result.content | Format-Table name, salary
```

**Response:** Employees sorted by salary from highest to lowest

---

### 5. Combined: Pagination + Sorting

**Request:**
```
GET /api/employees?page=0&size=5&sortBy=name&direction=asc
```

**PowerShell:**
```powershell
$result = Invoke-RestMethod -Uri "http://localhost:8080/api/employees?page=0&size=5&sortBy=name&direction=asc" -Method GET
$result.content | Format-Table id, name, department, salary
```

**Response:** First 5 employees, sorted by name alphabetically

---

### 6. Get Top 10 Highest Salaries

**Request:**
```
GET /api/employees?page=0&size=10&sortBy=salary&direction=desc
```

**PowerShell:**
```powershell
$top10 = Invoke-RestMethod -Uri "http://localhost:8080/api/employees?page=0&size=10&sortBy=salary&direction=desc" -Method GET
Write-Host "Top 10 Highest Salaries:"
$top10.content | Format-Table name, department, salary
```

---

## Sortable Fields

You can sort by any of the following fields:

- `id` - Employee ID (default)
- `name` - Employee name
- `email` - Email address
- `department` - Department name
- `salary` - Salary amount
- `createdAt` - Creation timestamp

## Common Use Cases

### Display All Employees in a Table (Paginated)

```powershell
$page = 0
$size = 20

do {
    $result = Invoke-RestMethod -Uri "http://localhost:8080/api/employees?page=$page&size=$size" -Method GET
    
    Write-Host "`nPage $($page + 1) of $($result.totalPages)"
    $result.content | Format-Table id, name, department, salary -AutoSize
    
    $page++
} while (-not $result.last)
```

### Find Employees by Department (with Pagination)

```powershell
# This would require adding a custom endpoint
# For now, fetch all and filter client-side
$all = Invoke-RestMethod -Uri "http://localhost:8080/api/employees?size=1000" -Method GET
$itEmployees = $all.content | Where-Object { $_.department -eq "IT" }
$itEmployees | Format-Table name, email, salary
```

### Get Employee Count

```powershell
$result = Invoke-RestMethod -Uri "http://localhost:8080/api/employees?page=0&size=1" -Method GET
Write-Host "Total Employees: $($result.totalElements)"
```

## Testing

Run the comprehensive pagination test:

```powershell
.\test-pagination.ps1
```

This will test:
- ✅ Multiple pages
- ✅ Different page sizes
- ✅ Sorting by different fields
- ✅ Sort directions (asc/desc)
- ✅ Combined pagination + sorting
- ✅ Default parameters

## Tips

1. **Performance**: Use appropriate page sizes (10-50 recommended)
2. **Large datasets**: Always use pagination instead of fetching all records
3. **Sorting**: Combine sorting with pagination for better UX
4. **Page calculation**: Remember pages are 0-indexed (first page = 0)

## Error Handling

Invalid page numbers don't cause errors - they return empty results:

```powershell
# Requesting page that doesn't exist
$result = Invoke-RestMethod -Uri "http://localhost:8080/api/employees?page=999&size=10" -Method GET
# Returns: content=[], totalElements=X, number=999, empty=true
```

---

**Your pagination is fully functional!** 🎉

For more examples, see `test-pagination.ps1`

