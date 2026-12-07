package com.sandev.virtualbookstoreapp.user.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class UserController {
    @GetMapping("/dashboard")
    public String showUserDashboard() {
        return "user/dashboard"; // Looks in templates/user/dashboard.html
    }

}
