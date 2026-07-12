package com.gymslot.controller;

import com.gymslot.dto.UserRegistrationDto;
import com.gymslot.service.UserService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/register")
public class UserController {
    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public String showRegistrationForm(Model model) {
        model.addAttribute("user", new UserRegistrationDto());
        return "register";
    }

    @PostMapping
    public String registerUserAccount(
            @ModelAttribute("user") @Valid UserRegistrationDto registrationDto,
            BindingResult result) {

        if (result.hasErrors()) {
            return "register";
        }

        try {
            userService.registerNewUser(registrationDto);
        } catch (RuntimeException e) {
            result.rejectValue("username", "user.exists", e.getMessage());
            return "register";
        }

        return "redirect:/login?success";
    }
}