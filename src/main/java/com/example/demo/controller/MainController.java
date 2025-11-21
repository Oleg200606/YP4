package com.example.demo.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class MainController {

    @GetMapping("/")
    public String home() {
        return "redirect:/store";
    }
    
    @GetMapping("/home")
    public String homePage() {
        return "home";
    }
}