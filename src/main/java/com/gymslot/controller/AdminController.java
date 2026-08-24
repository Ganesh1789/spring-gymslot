package com.gymslot.controller;

import com.gymslot.dto.MemberAttendanceDto;
import com.gymslot.dto.SlotViewDto;
import com.gymslot.model.Attendance;
import com.gymslot.model.Booking;
import com.gymslot.model.Membership;
import com.gymslot.model.Slot;
import com.gymslot.model.User;
import com.gymslot.service.AttendanceService;
import com.gymslot.service.BookingService;
import com.gymslot.service.MembershipService;
import com.gymslot.service.SlotService;
import com.gymslot.service.UserService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final BookingService bookingService;
    private final SlotService slotService;
    private final MembershipService membershipService;
    private final UserService userService;
    private final AttendanceService attendanceService;

    public AdminController(BookingService bookingService,
                           SlotService slotService,
                           MembershipService membershipService,
                           UserService userService,
                           AttendanceService attendanceService) {
        this.bookingService = bookingService;
        this.slotService = slotService;
        this.membershipService = membershipService;
        this.userService = userService;
        this.attendanceService = attendanceService;
    }

    @GetMapping
    public String showAdminDashboard(
            Model model,
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam(required = false) String success,
            @RequestParam(required = false) String error) {

        if (userDetails == null) {
            return "redirect:/login";
        }

        User adminUser = userService.findByUsername(userDetails.getUsername());
        List<Booking> allBookings = bookingService.getAllBookings();
        List<Membership> allMemberships = membershipService.getAllMemberships();
        List<Slot> allSlots = slotService.getAllSlots();
        List<User> allUsers = userService.getAllUsers();
        List<Attendance> todayAttendance = attendanceService.getTodayAttendance();
        List<Attendance> allAttendanceHistory = attendanceService.getAllAttendanceHistory();
        List<MemberAttendanceDto> memberAttendanceList = attendanceService.getMemberAttendanceSummaries();

        // Calculate Slot-by-Slot live metrics for today
        LocalDate today = LocalDate.now();
        List<SlotViewDto> slotViews = new ArrayList<>();
        for (Slot slot : allSlots) {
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

        // Real-Time Analytics Calculations
        long totalMembers = membershipService.getTotalMembershipsCount();
        long registeredAccounts = userService.getTotalUsersCount();
        long todayBookings = bookingService.getTodayTotalBookings();
        long todayAttendanceCount = attendanceService.getTodayAttendanceCount();
        long allTimeAttendanceCount = attendanceService.getAllTimeAttendanceCount();
        int totalDailyCapacity = slotService.getTotalDailyCapacity();
        int gymUtilizationRate = totalDailyCapacity > 0
                ? (int) Math.min(100, Math.round((todayBookings * 100.0) / totalDailyCapacity))
                : 0;

        // Model attributes
        model.addAttribute("adminUser", adminUser);
        model.addAttribute("username", userDetails.getUsername());
        model.addAttribute("allBookings", allBookings);
        model.addAttribute("allMemberships", allMemberships);
        model.addAttribute("allSlots", allSlots);
        model.addAttribute("slotViews", slotViews);
        model.addAttribute("allUsers", allUsers);
        model.addAttribute("todayAttendance", todayAttendance);
        model.addAttribute("allAttendanceHistory", allAttendanceHistory);
        model.addAttribute("memberAttendanceList", memberAttendanceList);

        // Analytics KPIs
        model.addAttribute("totalMembers", totalMembers);
        model.addAttribute("registeredAccounts", registeredAccounts);
        model.addAttribute("todayBookings", todayBookings);
        model.addAttribute("todayAttendanceCount", todayAttendanceCount);
        model.addAttribute("allTimeAttendanceCount", allTimeAttendanceCount);
        model.addAttribute("totalDailyCapacity", totalDailyCapacity);
        model.addAttribute("gymUtilizationRate", gymUtilizationRate);
        model.addAttribute("theme", (adminUser != null && adminUser.getTheme() != null) ? adminUser.getTheme() : "light");

        // Flash alerts
        model.addAttribute("successMsg", success);
        model.addAttribute("errorMsg", error);

        return "admin";
    }

    // --- MEMBER EDIT & CASH PLAN UPGRADE ---
    @PostMapping("/members/edit")
    public String adminEditMember(
            @RequestParam String userId,
            @RequestParam String fullName,
            @RequestParam String email,
            @RequestParam String plan,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate expiryDate) {

        try {
            userService.adminUpdateMember(userId, fullName, email, plan, expiryDate);
            return "redirect:/admin?success=" + URLEncoder.encode("Member record & plan successfully updated!", StandardCharsets.UTF_8);
        } catch (RuntimeException e) {
            return "redirect:/admin?error=" + URLEncoder.encode(e.getMessage(), StandardCharsets.UTF_8);
        }
    }

    // --- ATTENDANCE MANAGEMENT ---
    @PostMapping("/attendance/checkin")
    public String checkInFromBooking(@RequestParam String bookingId) {
        try {
            attendanceService.checkInFromBooking(bookingId);
            return "redirect:/admin?success=" + URLEncoder.encode("Member check-in recorded successfully!", StandardCharsets.UTF_8);
        } catch (RuntimeException e) {
            return "redirect:/admin?error=" + URLEncoder.encode(e.getMessage(), StandardCharsets.UTF_8);
        }
    }

    @PostMapping("/attendance/direct-checkin")
    public String directMemberCheckIn(@RequestParam String userId) {
        try {
            attendanceService.checkInMemberDirectly(userId);
            return "redirect:/admin?success=" + URLEncoder.encode("Member checked in successfully!", StandardCharsets.UTF_8);
        } catch (RuntimeException e) {
            return "redirect:/admin?error=" + URLEncoder.encode(e.getMessage(), StandardCharsets.UTF_8);
        }
    }

    @PostMapping("/attendance/walkin")
    public String checkInWalkIn(@RequestParam String membershipId) {
        try {
            attendanceService.checkInWalkIn(membershipId);
            return "redirect:/admin?success=" + URLEncoder.encode("Walk-in member checked in successfully!", StandardCharsets.UTF_8);
        } catch (RuntimeException e) {
            return "redirect:/admin?error=" + URLEncoder.encode(e.getMessage(), StandardCharsets.UTF_8);
        }
    }

    // --- MEMBERSHIP MANAGEMENT ---
    @PostMapping("/memberships/create")
    public String issueMembership(
            @RequestParam String membershipId,
            @RequestParam String fullName,
            @RequestParam String secretCode,
            @RequestParam String plan,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate expiryDate) {

        try {
            membershipService.createMembership(membershipId, fullName, secretCode, plan, expiryDate);
            return "redirect:/admin?success=" + URLEncoder.encode("Membership " + membershipId + " successfully issued for " + fullName + "!", StandardCharsets.UTF_8);
        } catch (RuntimeException e) {
            return "redirect:/admin?error=" + URLEncoder.encode(e.getMessage(), StandardCharsets.UTF_8);
        }
    }

    @PostMapping("/memberships/delete")
    public String deleteMembership(@RequestParam String id) {
        try {
            membershipService.deleteMembership(id);
            return "redirect:/admin?success=" + URLEncoder.encode("Membership record successfully revoked.", StandardCharsets.UTF_8);
        } catch (RuntimeException e) {
            return "redirect:/admin?error=" + URLEncoder.encode(e.getMessage(), StandardCharsets.UTF_8);
        }
    }

    // --- MASTER BOOKINGS MANAGEMENT ---
    @PostMapping("/bookings/cancel")
    public String adminCancelBooking(@RequestParam String bookingId) {
        try {
            bookingService.adminCancelBooking(bookingId);
            return "redirect:/admin?success=" + URLEncoder.encode("Booking was cancelled and slot capacity freed up.", StandardCharsets.UTF_8);
        } catch (RuntimeException e) {
            return "redirect:/admin?error=" + URLEncoder.encode(e.getMessage(), StandardCharsets.UTF_8);
        }
    }

    // --- TIME SLOTS & CAPACITY MANAGEMENT ---
    @PostMapping("/slots/create")
    public String createCustomSlot(
            @RequestParam String name,
            @RequestParam String timeRange,
            @RequestParam Integer capacity) {

        try {
            slotService.createSlot(name, timeRange, capacity);
            return "redirect:/admin?success=" + URLEncoder.encode("New time slot '" + name + "' added successfully!", StandardCharsets.UTF_8);
        } catch (RuntimeException e) {
            return "redirect:/admin?error=" + URLEncoder.encode(e.getMessage(), StandardCharsets.UTF_8);
        }
    }

    @PostMapping("/slots/update-capacity")
    public String updateSlotCapacity(
            @RequestParam String slotId,
            @RequestParam Integer capacity) {

        try {
            slotService.updateSlotCapacity(slotId, capacity);
            return "redirect:/admin?success=" + URLEncoder.encode("Slot capacity updated successfully!", StandardCharsets.UTF_8);
        } catch (RuntimeException e) {
            return "redirect:/admin?error=" + URLEncoder.encode(e.getMessage(), StandardCharsets.UTF_8);
        }
    }

    @PostMapping("/slots/delete")
    public String deleteSlot(@RequestParam String slotId) {
        try {
            slotService.deleteSlot(slotId);
            return "redirect:/admin?success=" + URLEncoder.encode("Slot removed from schedule.", StandardCharsets.UTF_8);
        } catch (RuntimeException e) {
            return "redirect:/admin?error=" + URLEncoder.encode(e.getMessage(), StandardCharsets.UTF_8);
        }
    }
}
