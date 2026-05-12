package com.example.SecureMe.controller;

import com.example.SecureMe.DTO.LoginDTO;
import com.example.SecureMe.DTO.RegistrationDTO;
import com.example.SecureMe.model.User;
import com.example.SecureMe.service.UserService;
import jakarta.annotation.PostConstruct;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    //show registration page
    @GetMapping("/register")
    public String showRegisterForm(Model model) {
        model.addAttribute("regDto", new RegistrationDTO());
        return "register";
    }


    //process registration
    @PostMapping("/register")
    public String registerUser(@Valid @ModelAttribute("regDto") RegistrationDTO regDto, BindingResult bindingResult, Model model, HttpSession session) {
        if (!regDto.getPassword().equals(regDto.getConfirmPassword())) {
            bindingResult.rejectValue("confirmPassword", "mismatch", "Passwords do not match!");
        }
        if (bindingResult.hasErrors()) {
            return "register";
        }
        System.out.println(bindingResult.getAllErrors());
        User user = userService.createUser(regDto);
        if (user == null) {
            bindingResult.rejectValue("email", "duplicate", "Email already exists!");
            return "register";
        } else {
            session.setAttribute("user", user);
            return "redirect:/";
        }
    }


    //show login page
    @GetMapping("/login")
    public String showLoginForm(Model model) {
        return "login";
    }


    //process login
    @PostMapping("/login")
    public String loginUser(@ModelAttribute LoginDTO loginDto, Model model, HttpSession session) {
        User user = userService.loginUser(loginDto);
        if (user == null) {
            model.addAttribute("loginError", true);
            return "login";
        }
        session.setAttribute("user", user);
        return "redirect:/";
    }

    //log user out
    @GetMapping("/logout")
    public String logoutUser(HttpSession session) {
        session.invalidate();
        return "redirect:/";
    }
}