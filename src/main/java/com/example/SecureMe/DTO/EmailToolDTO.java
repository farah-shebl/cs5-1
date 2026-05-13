package com.example.SecureMe.DTO;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class EmailToolDTO {
    @NotBlank(message = "Please paste some email text to scan.")
    @Size(
            min     = 20,
            max     = 5000,
            message = "Email text must be between 20 and 5000 characters.")
    @Pattern(
            regexp  = "[^<>]*",
            message = "Email text must not contain HTML characters (< or >).")
    private String emailText;

    public String getEmailText() {return emailText;}

    // trim() removes accidental leading/trailing blank lines from paste
    public void setEmailText(String emailText) {
        this.emailText = (emailText != null) ? emailText.trim() : emailText;}
}
