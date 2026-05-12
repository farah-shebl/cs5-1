package com.example.SecureMe.DTO;
import jakarta.validation.constraints.*;

public class RegistrationDTO {

        @NotBlank(message = "Name is required!")
        @Size(min = 3, max = 255, message="Name should be at least 3 characters long!")
        @Pattern(regexp = "^[a-zA-Z ]+$", message="Invalid name format!")
        private String name;

        @NotBlank(message = "Email is required!")
        @Email(message = "Invalid email format!")
        @Size(max = 255, message = "Email should be at most 255 characters long!")
        private String email;

        @NotBlank(message = "Password is required!")
        @Size(min = 8, max = 255,message="Password should be at least 8 characters long!")
        private String password;

        @NotBlank(message = "Must confirm password!")
        @Size(min = 8, max = 255, message="Password should be at least 8 characters long!")
        private String confirmPassword;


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

}
