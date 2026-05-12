package com.example.SecureMe.controller;

import com.example.SecureMe.DTO.BreachToolDTO;
import com.example.SecureMe.DTO.EmailToolDTO;
import com.example.SecureMe.DTO.LinkToolDTO;
import com.example.SecureMe.DTO.PasswordToolDTO;
import com.example.SecureMe.model.User;
import com.example.SecureMe.service.ToolService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class ToolController {

    @Autowired
    private ToolService toolService;


    @GetMapping("/tools/password")
    public String showPasswordPage(Model model) {
        model.addAttribute("passwordDto", new PasswordToolDTO());
        return "tools/password";
    }

    @PostMapping("/tools/password")
    public String analyzePassword(
            @Valid @ModelAttribute("passwordDto") PasswordToolDTO passwordDto,
            BindingResult bindingResult,
            HttpSession session,
            Model model) {

        if (bindingResult.hasErrors()) {
            return "tools/password";
        }

        User user = (User) session.getAttribute("user");

        try {
            ToolService.PasswordResult result = toolService.analyzePassword(passwordDto.getPassword(), user);
            model.addAttribute("result", result);
            model.addAttribute("submittedPassword", passwordDto.getPassword());
        } catch (Exception e) {
            model.addAttribute("error", "The analysis service is currently unavailable. " +
                    "Please make sure the Python server is running on port 5000.");
        }

        return "tools/password";
    }


    @GetMapping("/tools/link")
    public String showLinkPage(Model model) {
        model.addAttribute("linkDto", new LinkToolDTO());
        return "tools/link";
    }

    @PostMapping("/tools/link")
    public String checkLink(
            @Valid @ModelAttribute("linkDto") LinkToolDTO linkDto,
            BindingResult bindingResult,
            HttpSession session,
            Model model) {

        if (bindingResult.hasErrors()) {
            return "tools/link";
        }

        User user = (User) session.getAttribute("user");

        try {
            ToolService.LinkResult result = toolService.checkLink(linkDto.getUrl(), user);
            model.addAttribute("result", result);
            model.addAttribute("submittedUrl", linkDto.getUrl());
        } catch (Exception e) {
            model.addAttribute("error", "The analysis service is currently unavailable. " +
                    "Please make sure the Python server is running on port 5000.");
        }

        return "tools/link";
    }


    @GetMapping("/tools/email")
    public String showEmailPage(Model model) {
        model.addAttribute("emailDto", new EmailToolDTO());
        return "tools/email";
    }

    @PostMapping("/tools/email")
    public String detectEmailScam(
            @Valid @ModelAttribute("emailDto") EmailToolDTO emailDto,
            BindingResult bindingResult,
            HttpSession session,
            Model model) {

        if (bindingResult.hasErrors()) {
            return "tools/email";
        }

        User user = (User) session.getAttribute("user");

        try {
            ToolService.EmailResult result = toolService.detectEmailScam(emailDto.getEmailText(), user);
            model.addAttribute("result", result);
            model.addAttribute("submittedEmail", emailDto.getEmailText());
        } catch (Exception e) {
            model.addAttribute("error", "The analysis service is currently unavailable. " +
                    "Please make sure the Python server is running on port 5000.");
        }

        return "tools/email";
    }


    @GetMapping("/tools/breach")
    public String showBreachPage(Model model) {
        model.addAttribute("breachDto", new BreachToolDTO());
        return "tools/breach";
    }

    @PostMapping("/tools/breach")
    public String checkBreach(
            @Valid @ModelAttribute("breachDto") BreachToolDTO breachDto,
            BindingResult bindingResult,
            HttpSession session,
            Model model) {

        if (bindingResult.hasErrors()) {
            return "tools/breach";
        }

        User user = (User) session.getAttribute("user");

        try {
            ToolService.BreachResult result = toolService.checkBreach(breachDto.getIdentifier(), user);
            model.addAttribute("result", result);
            model.addAttribute("submittedIdentifier", breachDto.getIdentifier());
        } catch (Exception e) {
            model.addAttribute("error", "The analysis service is currently unavailable. " +
                    "Please make sure the Python server is running on port 5000.");
        }

        return "tools/breach";
    }
}