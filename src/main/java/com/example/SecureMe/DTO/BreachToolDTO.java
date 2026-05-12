package com.example.SecureMe.DTO;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class BreachToolDTO {
    @NotBlank(message = "Please enter an email or username to check.")
    @Size(
        min  = 3,
        max  = 255,
        message = "Identifier must be between 3 and 255 characters.")
    private String identifier;

    public String getIdentifier() {
        return identifier;
    }

    // replaceAll(" ", "") removes spaces in email addresses and usernames
    public void setIdentifier(String identifier) {
        this.identifier = (identifier != null) ? identifier.replaceAll(" ", "") : identifier;}
}
