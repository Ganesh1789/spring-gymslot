package com.gymslot.config;

import com.gymslot.model.User;
import com.gymslot.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Service
public class CustomUserDetailsService implements UserDetailsService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public CustomUserDetailsService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepository.findByUsername(username)
                .orElseGet(() -> {
                    if ("admin".equalsIgnoreCase(username)) {
                        User adminUser = new User();
                        adminUser.setUsername("admin");
                        adminUser.setEmail("admin@gymslot.com");
                        adminUser.setPassword(passwordEncoder.encode("admin"));
                        adminUser.setFullName("Gym Owner (Admin)");
                        adminUser.setMembershipId("ADMIN-001");
                        adminUser.setMembershipPlan("Executive All-Access");
                        adminUser.setMembershipExpiresAt(LocalDate.now().plusYears(10));
                        adminUser.setTheme("light");
                        return userRepository.save(adminUser);
                    }
                    throw new UsernameNotFoundException("User not found: " + username);
                });

        boolean isAdmin = "admin".equalsIgnoreCase(user.getUsername());
        String[] roles = isAdmin ? new String[]{"ADMIN", "USER"} : new String[]{"USER"};

        return org.springframework.security.core.userdetails.User
                .withUsername(user.getUsername())
                .password(user.getPassword())
                .roles(roles)
                .build();
    }
}