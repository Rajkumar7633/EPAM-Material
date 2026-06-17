package com.epam.edp.demo.dto.booking;

public class CustomerDetailsDTO {
    private String name;
    private String email;
    private String guests;
    private String documents;

    public CustomerDetailsDTO() {}

    public CustomerDetailsDTO(String name, String email, String guests, String documents) {
        this.name = name;
        this.email = email;
        this.guests = guests;
        this.documents = documents;
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getGuests() { return guests; }
    public void setGuests(String guests) { this.guests = guests; }
    public String getDocuments() { return documents; }
    public void setDocuments(String documents) { this.documents = documents; }
}
