package com.example.SecureMe.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/profile")
public class ProfileController {

    //show profile
    @GetMapping()
    public String showUserProfile() { return "profile"; }

    //update profile
    @PostMapping("/update")
    public String updateUserProfile () {
        return"";
    }

    //delete account
    @PostMapping("/delete")
    public String deleteUserAccount() {
        return"";
    }

    //change pass
    @PostMapping("/changepass")
    public String changeUserPassword() {
        return"";
    }
}
