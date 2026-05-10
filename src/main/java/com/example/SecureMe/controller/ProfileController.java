package com.example.SecureMe.controller;

import com.example.SecureMe.DTO.PasswordDTO;
import com.example.SecureMe.DTO.UpdateProfileDTO;
import com.example.SecureMe.model.User;
import com.example.SecureMe.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/profile")
public class ProfileController {

    private final UserService userService;

    public ProfileController(UserService userService) {
        this.userService = userService;
    }

    //show profile
    @GetMapping("/view")
    public String showUserProfile(HttpSession session) {
//        User user = (User) session.getAttribute("user");
//        if(user == null) {
//            return "redirect:/login";
//        }
        return "profile";
    }

    //show update profile page
    @GetMapping("/update")
    public String showUpdateProfilePage(HttpSession session) {
//        User user = (User) session.getAttribute("user");
//        if(user == null) {
//            return "redirect:/login";
//        }
        return "edit-profile";
    }

    //process updating
    @PostMapping("/update")
    public String updateUserProfile (HttpSession session, @ModelAttribute UpdateProfileDTO updateDto, Model model) {
        User user = (User) session.getAttribute("user");
        if(user == null) {
            return "redirect:/login";
        }

        user = userService.updateProfile(updateDto, user);
        if(user == null) {
            model.addAttribute("error", "Email already in use!");
            return "edit-profile";
        }
        else {
            session.setAttribute("user", user);
            return "redirect:/profile/view";
        }
    }


    //show change password page
    @GetMapping("/change-password")
    public String showChangePasswordPage(HttpSession session) {
        User user = (User) session.getAttribute("user");
        if(user == null) {
            return "redirect:/login";
        }
        return "change-password";
    }

    //change pass
    @PostMapping("/change-password")
    public String changeUserPassword(HttpSession session, @ModelAttribute PasswordDTO passDto, Model model) {
        User user = (User) session.getAttribute("user");
        if(user == null) {
            return "redirect:/login";
        }
        user = userService.changePassword(passDto, user);
        if(user == null) {
            model.addAttribute("error", "Invaild current password or new password!");
            return "change-password";
        } else {
            session.setAttribute("user", user);
            return "redirect:/profile/view";
        }

    }

    //delete account
    @PostMapping("/delete")
    public String deleteUserAccount(HttpSession session) {
        User user = (User) session.getAttribute("user");
        if(user == null) {
            return "redirect:/login";
        }
        userService.deleteAccount(user);
        session.invalidate();
        return "redirect:/home";
    }
}
