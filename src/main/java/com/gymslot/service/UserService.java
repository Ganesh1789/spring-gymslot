package com.gymslot.service;

import com.gymslot.dto.UserRegistrationDto;
import com.gymslot.model.Membership;
import com.gymslot.model.User;
import com.gymslot.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final MembershipService membershipService;

    @Autowired
    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder, MembershipService membershipService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.membershipService = membershipService;
    }

    public User registerNewUser(UserRegistrationDto registrationDto) {
        // 1. Verify Gym Membership Credentials first
        Membership membership = membershipService.validateAndClaimMembership(
                registrationDto.getMembershipId(),
                registrationDto.getFullName(),
                registrationDto.getSecretCode(),
                registrationDto.getUsername()
        );

        // 2. Check if username or email already taken
        if (userRepository.existsByUsername(registrationDto.getUsername())) {
            throw new RuntimeException("Username '" + registrationDto.getUsername() + "' is already taken.");
        }

        if (userRepository.existsByEmail(registrationDto.getEmail())) {
            throw new RuntimeException("Email '" + registrationDto.getEmail() + "' is already registered.");
        }

        // 3. Create User linked with verified membership data
        User user = new User();
        user.setUsername(registrationDto.getUsername());
        user.setEmail(registrationDto.getEmail());
        user.setPassword(passwordEncoder.encode(registrationDto.getPassword()));
        user.setMembershipId(membership.getMembershipId());
        user.setFullName(membership.getFullName());
        user.setMembershipPlan(membership.getPlan() != null ? membership.getPlan() : "Standard");
        user.setMembershipExpiresAt(membership.getExpiryDate() != null ? membership.getExpiryDate() : LocalDate.now().plusYears(1));
        user.setTheme("light"); // Default starting theme is Clean Daylight

        return userRepository.save(user);
    }

    public User findByUsername(String username) {
        if (username == null || username.trim().isEmpty()) {
            username = "admin";
        }
        final String searchName = username;
        User user = userRepository.findByUsername(searchName)
                .orElseGet(() -> {
                    // Auto-provision user record in MongoDB (e.g. For admin or default logins)
                    User newUser = new User();
                    newUser.setUsername(searchName);
                    newUser.setEmail(searchName.toLowerCase() + "@gymslot.com");
                    newUser.setPassword(passwordEncoder.encode("admin"));
                    newUser.setFullName("Gym Owner (Admin)");
                    newUser.setMembershipId("ADMIN-001");
                    newUser.setMembershipPlan("Executive All-Access");
                    newUser.setMembershipExpiresAt(LocalDate.now().plusYears(10));
                    newUser.setTheme("light");
                    return userRepository.save(newUser);
                });

        // Default to light if theme is null
        if (user.getTheme() == null) {
            user.setTheme("light");
            userRepository.save(user);
        }
        return user;
    }

    public void updateUserTheme(String username, String theme) {
        User user = findByUsername(username);
        user.setTheme(theme != null && (theme.equalsIgnoreCase("dark") || theme.equalsIgnoreCase("magma")) ? "dark" : "light");
        userRepository.save(user);
    }

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public long getTotalUsersCount() {
        return userRepository.count();
    }

    public User adminUpdateMember(String userId, String fullName, String email, String plan, LocalDate expiryDate) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with ID: " + userId));

        if (fullName != null && !fullName.trim().isEmpty()) {
            user.setFullName(fullName.trim());
        }
        if (email != null && !email.trim().isEmpty()) {
            user.setEmail(email.trim());
        }
        if (plan != null && !plan.trim().isEmpty()) {
            user.setMembershipPlan(plan.trim());
            user.setPendingUpgradePlan(null); // Clear pending upgrade once applied
        }
        if (expiryDate != null) {
            user.setMembershipExpiresAt(expiryDate);
        }

        // Update corresponding membership document if linked
        if (user.getMembershipId() != null) {
            try {
                membershipService.updateMembershipPlan(user.getMembershipId(), plan, expiryDate);
            } catch (Exception ignored) {}
        }

        return userRepository.save(user);
    }

    public void requestPlanUpgrade(String username, String newPlan) {
        User user = findByUsername(username);
        user.setPendingUpgradePlan(newPlan);
        user.setUpgradeRequestedAt(LocalDateTime.now());
        userRepository.save(user);
    }
}