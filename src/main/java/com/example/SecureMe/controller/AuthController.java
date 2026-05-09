package com.example.SecureMe.controller;

import com.example.SecureMe.DTO.AdminLoginDTO;
import com.example.SecureMe.DTO.LoginDTO;
import com.example.SecureMe.DTO.RegistrationDTO;
import com.example.SecureMe.model.User;
import com.example.SecureMe.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    //show registration page
    @GetMapping("/register")
    public String showRegisterForm() {
        return "register";
    }


    //process registration
    @PostMapping("/register") //add to sesh
    public String registerUser(@ModelAttribute RegistrationDTO regDto, Model model, HttpSession session) {
        User user = userService.createUser(regDto);
        if(user == null) {
            model.addAttribute("error", "Email already exists!");
            return "register";
        }
        else {
            session.setAttribute("user", user);
            return "redirect:/home";
        }
    }


    //show login page
    @GetMapping("/login")
    public String showLoginForm() {
        return "login";
    }


    //process login
    @PostMapping("/login")
    public String loginUser(@ModelAttribute LoginDTO loginDto, Model model, HttpSession session) {
        User user = userService.loginUser(loginDto);
        if(user == null) {
            model.addAttribute("error", "Invalid email or password!");
            return "login";
        } else {
            session.setAttribute("user", user);
            return "redirect:/home";
        }
    }

    //log user out
    @GetMapping("/logout")
    public String logoutUser(HttpSession session) {
        session.invalidate();
        return"redirect:/login";
    }

// -----------------------------------------------------------------------------------------------------------
    //i feel like this belongs to either a separate AdminAuthController or the existing AdminController

    //show admin login page
    @GetMapping("/admin/login")
    public String showAdminLoginForm() { return "adminLogin"; }

    //process admin login
    @PostMapping("/admin/login")
    public String loginAdmin(@ModelAttribute AdminLoginDTO adminDto, Model model, HttpSession session) {
        User admin = userService.loginAdmin(adminDto);
        if(admin == null) {
            model.addAttribute("error", "Invalid email or password!");
            return "/admin/login";
        } else {
            session.setAttribute("admin", admin);
            return "redirect:/admin/home";
        }

    }

}
