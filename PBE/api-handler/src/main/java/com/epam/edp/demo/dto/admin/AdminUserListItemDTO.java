package com.epam.edp.demo.dto.admin;

public class AdminUserListItemDTO {
    private String id;
    private String name;
    private String email;
    private String lastLoginDate;
    private String dateAdded;
    private String status;
    private boolean registered;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getLastLoginDate() { return lastLoginDate; }
    public void setLastLoginDate(String lastLoginDate) { this.lastLoginDate = lastLoginDate; }
    public String getDateAdded() { return dateAdded; }
    public void setDateAdded(String dateAdded) { this.dateAdded = dateAdded; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public boolean isRegistered() { return registered; }
    public void setRegistered(boolean registered) { this.registered = registered; }
}

