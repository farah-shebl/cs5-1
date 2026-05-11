package com.example.SecureMe.DTO;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class PasswordToolDTO {
    @NotBlank(message = "Please enter a password to analyse.")
    @Size(min = 1, max = 128, message = "Password must be between 1 and 128 characters.")
    private String password;

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
