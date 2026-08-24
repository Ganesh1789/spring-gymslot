package com.gymslot.controller;

import com.gymslot.dto.SlotViewDto;
import com.gymslot.model.Booking;
import com.gymslot.model.Slot;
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
import java.time.temporal.ChronoUnit;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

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
    public String showSlots(
            Model model,
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam(required = false) String error,
            @RequestParam(required = false) String success,
            @RequestParam(required = false) String cancelled,
            @RequestParam(required = false) String upgraded) {

        if (userDetails == null) {
            return "redirect:/login";
        }

        User user = userService.findByUsername(userDetails.getUsername());
        List<Slot> slots = slotService.getAllSlots();
        if (slots == null) {
            slots = Collections.emptyList();
        }

        // Build pre-computed SlotViewDto list
        LocalDate today = LocalDate.now();
        List<SlotViewDto> slotViews = new ArrayList<>();
        for (Slot slot : slots) {
            int cap = (slot.getCapacity() != null && slot.getCapacity() > 0) ? slot.getCapacity() : 20;
            long booked = bookingService.getBookingCountForSlot(slot, today);
            int percentage = (int) Math.min(100, Math.round((booked * 100.0) / cap));

            String badgeClass = percentage < 50 ? "badge-available" : (percentage < 85 ? "badge-filling" : "badge-full");
            String badgeText = percentage < 50 ? "Available" : (percentage < 85 ? "Filling Fast" : "Critical");
            String fillClass = percentage < 50 ? "fill-available" : (percentage < 85 ? "fill-filling" : "fill-full");

            slotViews.add(SlotViewDto.builder()
                    .name(slot.getName() != null ? slot.getName() : "Slot")
                    .timeRange(slot.getTimeRange() != null ? slot.getTimeRange() : "N/A")
                    .capacity(cap)
                    .bookedCount(booked)
                    .percentage(percentage)
                    .badgeClass(badgeClass)
                    .badgeText(badgeText)
                    .fillClass(fillClass)
                    .build());
        }

        // Partition user's reservations into Upcoming and Past History
        List<Booking> upcomingBookings = bookingService.getUpcomingBookings(user);
        List<Booking> pastBookings = bookingService.getPastBookings(user);

        // Days remaining on membership
        long daysRemaining = 0;
        if (user != null && user.getMembershipExpiresAt() != null) {
            daysRemaining = Math.max(0, ChronoUnit.DAYS.between(today, user.getMembershipExpiresAt()));
        }

        model.addAttribute("slots", slots);
        model.addAttribute("slotViews", slotViews);
        model.addAttribute("upcomingBookings", upcomingBookings);
        model.addAttribute("pastBookings", pastBookings);
        model.addAttribute("bookings", bookingService.getUserBookings(user));
        model.addAttribute("daysRemaining", daysRemaining);
        model.addAttribute("theme", (user != null && user.getTheme() != null) ? user.getTheme() : "light");
        model.addAttribute("username", userDetails.getUsername());
        model.addAttribute("user", user);

        // Feedback parameters
        model.addAttribute("errorMsg", error);
        model.addAttribute("successMsg", success != null ? "Slot reservation confirmed successfully." : null);
        model.addAttribute("cancelledMsg", cancelled != null ? "Reservation cancelled successfully." : null);
        model.addAttribute("upgradedMsg", upgraded != null ? "Plan upgrade request submitted! Please complete payment at the front desk." : null);

        return "slots";
    }

    @PostMapping("/book")
    public String bookSlot(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam String slot,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate bookingDate,
            @RequestParam String workoutType,
            @RequestParam(required = false) String notes) {

        if (userDetails == null) {
            return "redirect:/login";
        }

        User user = userService.findByUsername(userDetails.getUsername());

        try {
            bookingService.bookSlot(user, slot, bookingDate, workoutType, notes);
        } catch (RuntimeException e) {
            return "redirect:/slots?error=" + URLEncoder.encode(e.getMessage() != null ? e.getMessage() : "Booking failed", StandardCharsets.UTF_8);
        }

        return "redirect:/slots?success=true";
    }

    @PostMapping("/cancel")
    public String cancelBooking(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam String bookingId) {

        if (userDetails == null) {
            return "redirect:/login";
        }

        User user = userService.findByUsername(userDetails.getUsername());

        try {
            bookingService.cancelBooking(bookingId, user);
        } catch (RuntimeException e) {
            return "redirect:/slots?error=" + URLEncoder.encode(e.getMessage() != null ? e.getMessage() : "Cancellation failed", StandardCharsets.UTF_8);
        }

        return "redirect:/slots?cancelled=true";
    }

    @PostMapping("/membership/upgrade")
    public String requestPlanUpgrade(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam String targetPlan) {

        if (userDetails == null) {
            return "redirect:/login";
        }

        userService.requestPlanUpgrade(userDetails.getUsername(), targetPlan);
        return "redirect:/slots?upgraded=true";
    }

    @PostMapping("/theme")
    public String updateTheme(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam String theme) {

        if (userDetails != null) {
            userService.updateUserTheme(userDetails.getUsername(), theme);
        }
        return "redirect:/slots";
    }
}