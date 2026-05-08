package com.example.SecureMe.DTO;

import jakarta.validation.constraints.*;

public class LoginDTO {

    @NotBlank
    @Email
    @Size(max = 255)
    private String email;

    @NotBlank
    @Size(min = 8, max = 255)
    private String password;

    @NotBlank
    @Size(max = 50)
    private String role;


    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email.replaceAll(" ", "");
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password.replaceAll(" ", "");
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role.replaceAll(" ", "");
    }
}
