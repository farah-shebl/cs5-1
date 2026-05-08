package com.example.SecureMe.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class AuthController {

    //show login page
    @GetMapping("/login")
    public String showLoginForm() {
        return "login";
    }

    //process login
    @PostMapping("/login")
    public String loginUser() {
        return "";
    }

    //show registration page
    @GetMapping("/register")
    public String showRegisterForm() {
        return "register";
    }

    //process registration
    @PostMapping("/register")
    public String registerUser() {

        return "";
    }

}
