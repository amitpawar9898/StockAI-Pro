package com.stockmarket.controller;

import com.stockmarket.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class PageController {

    private final UserService userService;

    public PageController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/")
    public String index() { return "app"; }

    @GetMapping("/app")
    public String app() { return "app"; }

    @GetMapping("/login")
    public String login() { return "login"; }

    @GetMapping("/register")
    public String registerPage() { return "register"; }

    /** Form-based registration (called from register.html POST) */
    @PostMapping("/api/auth/register-form")
    public String registerForm(@RequestParam String username,
                               @RequestParam String email,
                               @RequestParam String fullName,
                               @RequestParam String password,
                               Model model) {
        try {
            userService.registerUser(username, email, fullName, password);
            return "redirect:/login?registered=true";
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            return "register";
        }
    }
}
