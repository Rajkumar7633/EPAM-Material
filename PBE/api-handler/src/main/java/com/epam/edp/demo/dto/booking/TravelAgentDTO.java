package com.epam.edp.demo.dto.booking;

public class TravelAgentDTO {
    private String name;
    private String email;
    private String phone;
    private String messenger;

    public TravelAgentDTO(String name, String email, String phone, String messenger) {
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.messenger = messenger;
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getMessenger() { return messenger; }
    public void setMessenger(String messenger) { this.messenger = messenger; }
}
