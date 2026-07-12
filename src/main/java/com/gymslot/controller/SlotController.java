package com.gymslot.controller;

import com.gymslot.model.User;
import com.gymslot.service.BookingService;
import com.gymslot.service.SlotService;
import com.gymslot.service.UserService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDate;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@Controller
@RequestMapping("/slots")
public class SlotController {
    private final SlotService slotService;
    private final BookingService bookingService;
    private final UserService userService;

    public SlotController(SlotService slotService, BookingService bookingService, UserService userService) {
        this.slotService = slotService;
        this.bookingService = bookingService;
        this.userService = userService;
    }

    @GetMapping
    public String showSlots(Model model, @AuthenticationPrincipal UserDetails userDetails) {
        User user = userService.findByUsername(userDetails.getUsername());
        model.addAttribute("slots", slotService.getAllSlots());
        model.addAttribute("bookings", bookingService.getUserBookings(user));
        model.addAttribute("theme", user.getTheme());
        return "slots";
    }

    @PostMapping("/book")
    public String bookSlot(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam String slot,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate bookingDate,
            @RequestParam String workoutType,
            @RequestParam(required = false) String notes) {

        User user = userService.findByUsername(userDetails.getUsername());

        try {
            bookingService.bookSlot(user, slot, bookingDate, workoutType, notes);
        } catch (RuntimeException e) {
            return "redirect:/slots?error=" + URLEncoder.encode(e.getMessage(), StandardCharsets.UTF_8);
        }

        return "redirect:/slots?success";
    }

    @PostMapping("/cancel")
    public String cancelBooking(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam String bookingId) {

        User user = userService.findByUsername(userDetails.getUsername());

        try {
            bookingService.cancelBooking(bookingId, user);
        } catch (RuntimeException e) {
            return "redirect:/slots?error=" + URLEncoder.encode(e.getMessage(), StandardCharsets.UTF_8);
        }

        return "redirect:/slots?cancelled";
    }

    @PostMapping("/theme")
    public String updateTheme(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam String theme) {

        userService.updateUserTheme(userDetails.getUsername(), theme);
        return "redirect:/slots";
    }
}