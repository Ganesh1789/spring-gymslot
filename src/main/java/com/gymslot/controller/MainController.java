package com.gymslot.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class MainController {

    @GetMapping("/")
    public String home() {
        return "index"; // Now points to index.html instead of home.html
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }
}