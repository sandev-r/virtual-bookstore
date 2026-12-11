package com.sandev.virtualbookstoreapp.admin.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/admin")
public class AdminViewController {
    @GetMapping("/login")
    public String showAdminLoginPage() { return "admin/login"; }

    @GetMapping("/dashboard")
    public String showAdminDashboard() { return "admin/dashboard"; }

    @GetMapping("/books")
    public String booksPage() { return "admin/books"; }
}
