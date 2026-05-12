package com.example.SecureMe.DTO;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class PasswordDTO {
    @NotBlank
    @Size(min = 8, max = 255)
    private String currPassword;

    @NotBlank
    @Size(min = 8, max = 255)
    private String newPassword;

    @NotBlank
    @Size(min = 8, max = 255)
    private String confirmedPassword;

    @NotBlank
    @Size(max = 50)
    private String role = "USER";


    public String getCurrPassword() {
        return currPassword;
    }

    public void setCurrPassword(String currPassword) {
        this.currPassword = currPassword.replaceAll(" ", "");
    }

    public String getNewPassword() {
        return newPassword;
    }

    public void setNewPassword(String newPassword) {
        this.newPassword = newPassword.replaceAll(" ", "");
    }

    public String getConfirmedPassword() {
        return confirmedPassword;
    }

    public void setConfirmedPassword(String confirmedPassword) {
        this.confirmedPassword = confirmedPassword.replaceAll(" ", "");
    }

    public String getRole() {
        return role;
    }
}
