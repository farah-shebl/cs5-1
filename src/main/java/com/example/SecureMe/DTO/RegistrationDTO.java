package com.example.SecureMe.DTO;
import jakarta.validation.constraints.*;

public class RegistrationDTO {

        @NotBlank
        @Size(min = 3, max = 255)
        private String name;

        @NotBlank
        @Email
        @Size(max = 255)
        private String email;

        @NotBlank
        @Size(min = 8, max = 255)
        private String password;

        @NotBlank
        @Size(min = 8, max = 255)
        private String confirmPassword;


        private String role;


        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getEmail() {
            return email;
        }

        public void setEmail(String email) {
            this.email = email;
        }

        public String getPassword() {
            return password;
        }

        public void setPassword(String password) {
            this.password = password.replaceAll(" ", "");
        }

        public String getConfirmPassword() {
            return confirmPassword;
        }

        public void setConfirmPassword(String confirmPassword) { this.confirmPassword = confirmPassword.replaceAll(" ", ""); }

        public String getRole() {
            return role;
        }

        public void setRole(String role) {
                this.role = role.replaceAll(" ", "");
        }

}
