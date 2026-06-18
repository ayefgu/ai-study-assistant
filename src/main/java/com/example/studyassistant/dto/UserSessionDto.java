package com.example.studyassistant.dto;

public class UserSessionDto {

    private Long id;
    private String email;
    private String username;
    private String role;

    public UserSessionDto() {
    }

    public UserSessionDto(Long id, String email, String role) {
        this.id = id;
        this.email = email;
        this.role = role;
        this.username = email != null && email.contains("@")
                ? email.substring(0, email.indexOf("@"))
                : email;
    }

    public Long getId() {
        return id;
    }

    public String getEmail() {
        return email;
    }

    public String getUsername() {
        return username;
    }

    public String getRole() {
        return role;
    }

    public boolean isAdmin() {
        return "admin".equalsIgnoreCase(role);
    }

    public boolean isGuest() {
        return "guest".equalsIgnoreCase(role);
    }
}