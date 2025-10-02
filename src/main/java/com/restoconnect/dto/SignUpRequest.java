package com.restoconnect.dto;

import com.restoconnect.model.User;

public class SignUpRequest {
    private String fullName;
    private String email;
    private String password;
    private User.Role role = User.Role.USER;

    public SignUpRequest() {}

    public SignUpRequest(String fullName, String email, String password, User.Role role) {
        this.fullName = fullName;
        this.email = email;
        this.password = password;
        this.role = role;
    }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public User.Role getRole() { return role; }
    public void setRole(User.Role role) { this.role = role; }
}