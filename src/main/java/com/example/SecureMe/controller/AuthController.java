package com.example.SecureMe.controller;

import com.example.SecureMe.DTO.AdminLoginDTO;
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

    @PostConstruct
    public void appInit() {
        System.out.println("APPLICATION STARTED");
    }
    //show homepage
    @GetMapping("/")
    public String showHome() { return "home"; }


    //show about page
    @GetMapping("/about")
    public String showAbout() { return "about"; }


    //show registration page
    @GetMapping("/register")
    public String showRegisterForm(Model model) {
        model.addAttribute("regDto", new RegistrationDTO());
        return "register";
    }


    //process registration
    @PostMapping("/register")
    public String registerUser(@Valid @ModelAttribute("regDto") RegistrationDTO regDto, BindingResult bindingResult, Model model, HttpSession session) {
        System.out.println("HAS ERRORS: " + bindingResult.hasErrors());
        System.out.println("ERRORS: " + bindingResult.getAllErrors());
        //        if (bindingResult.hasErrors()) {
//            return "register";
//        }
        User user = userService.createUser(regDto);
        if(user == null) {
            model.addAttribute("error", "Email already exists or password not confirmed!");
            return "register";
        }
        else {
            session.setAttribute("user", user);
            return "redirect:/";
        }
    }


    //show login page
    @GetMapping("/login")
    public String showLoginForm(Model model, @RequestParam(required=false) String error, @RequestParam(required=false) String logout) {
        if (error != null) {
            model.addAttribute("loginError", true);
        }

        if (logout != null) {
            model.addAttribute("logoutSuccess", true);
        }

        return "login";
    }


    //process login
    @PostMapping("/login")
    public String loginUser(@ModelAttribute LoginDTO loginDto, Model model, HttpSession session) {
        User user = userService.loginUser(loginDto);
        if(user == null) {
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
