package com.example.demo.controller;

import com.example.demo.model.User;
import com.example.demo.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
public class AuthController {

    private final UserService userService;

    @Autowired
    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/login")
    public String showLoginForm() {
        return "auth/login";
    }

    @GetMapping("/register")
    public String showRegistrationForm(Model model) {
        model.addAttribute("user", new User());
        return "auth/register";
    }

    @PostMapping("/register")
    public String registerUser(@Valid @ModelAttribute("user") User user, 
                             BindingResult result, 
                             Model model) {
        if (result.hasErrors()) {
            return "auth/register";
        }

        if (user.getPassword() == null || user.getPassword().length() < 6) {
            result.rejectValue("password", "error.user", "Пароль должен содержать минимум 6 символов");
            return "auth/register";
        }

        if (!user.getPassword().matches(".*[!@#$%^&*(),.?\":{}|<>].*")) {
            result.rejectValue("password", "error.user", "Пароль должен содержать хотя бы один специальный символ");
            return "auth/register";
        }

        try {
            userService.registerNewUser(user);
            model.addAttribute("success", "Регистрация прошла успешно! Теперь вы можете войти.");
            return "auth/login";
        } catch (RuntimeException e) {
            model.addAttribute("error", e.getMessage());
            return "auth/register";
        }
    }

    @GetMapping("/access-denied")
    public String accessDenied() {
        return "error/access-denied";
    }
}