package com.officesupply.dto;

public class SignupRequest {
    private String email;
    private String password;
    private String role; // ADMIN or EMPLOYEE

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
}
