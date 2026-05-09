package com.example.SecureMe.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class ToolController {

    @GetMapping("/tools/password")
    public String password() {
        return "tools/password";
    }

    @GetMapping("/tools/breach")
    public String breach() {
        return "tools/breach";
    }

    @GetMapping("/tools/email")
    public String email() {
        return "tools/email";
    }

    @GetMapping("/tools/link")
    public String link() {
        return "tools/link";
    }
}