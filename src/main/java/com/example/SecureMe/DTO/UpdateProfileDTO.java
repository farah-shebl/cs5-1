package com.example.SecureMe.DTO;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class UpdateProfileDTO {

    @NotBlank
    @Size(min = 3, max = 255)
    private String name;

    @NotBlank
    @Email
    @Size(max = 255)
    private String email;

    @NotBlank
    @Size(max = 50)
    private String role = "USER";


    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name.replaceAll(" ", "");
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email.replaceAll(" ", "");
    }

    public String getRole() {
        return role;
    }
}
