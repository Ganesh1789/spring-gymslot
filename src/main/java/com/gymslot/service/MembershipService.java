package com.gymslot.service;

import com.gymslot.model.Membership;
import com.gymslot.repository.MembershipRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

@Service
public class MembershipService {

    private final MembershipRepository membershipRepository;

    @Autowired
    public MembershipService(MembershipRepository membershipRepository) {
        this.membershipRepository = membershipRepository;
    }

    @PostConstruct
    public void initMemberships() {
        // Always ensure the Universal Demo Membership exists for interviewers & testers
        if (!membershipRepository.existsByMembershipId("DEMO-2026")) {
            Membership demoMembership = Membership.builder()
                    .membershipId("DEMO-2026")
                    .fullName("Demo Athlete")
                    .secretCode("GYM@DEMO")
                    .plan("VIP All-Access (Annual)")
                    .expiryDate(LocalDate.now().plusYears(1))
                    .registered(false)
                    .universalDemo(true)
                    .build();
            membershipRepository.save(demoMembership);
        }

        // Seed other sample memberships if collection is small
        if (membershipRepository.count() <= 1) {
            List<Membership> sampleMembers = Arrays.asList(
                    Membership.builder()
                            .membershipId("MEM-1001")
                            .fullName("Ganesh Patil")
                            .secretCode("GYM@2026")
                            .plan("Annual Gold")
                            .expiryDate(LocalDate.now().plusYears(1))
                            .registered(false)
                            .universalDemo(false)
                            .build(),
                    Membership.builder()
                            .membershipId("MEM-1002")
                            .fullName("Soham Shinde")
                            .secretCode("FIT@8890")
                            .plan("6 Months Platinum")
                            .expiryDate(LocalDate.now().plusMonths(6))
                            .registered(false)
                            .universalDemo(false)
                            .build()
            );
            membershipRepository.saveAll(sampleMembers);
        }
    }

    public List<Membership> getAllMemberships() {
        return membershipRepository.findAll();
    }

    public Membership createMembership(String membershipId, String fullName, String secretCode, String plan, LocalDate expiryDate) {
        if (membershipId == null || membershipId.trim().isEmpty()) {
            throw new RuntimeException("Membership ID is required");
        }
        if (fullName == null || fullName.trim().isEmpty()) {
            throw new RuntimeException("Member Full Name is required");
        }
        if (secretCode == null || secretCode.trim().isEmpty()) {
            throw new RuntimeException("Secret Code is required");
        }

        String cleanId = membershipId.trim().toUpperCase();
        if (membershipRepository.existsByMembershipId(cleanId)) {
            throw new RuntimeException("Membership ID '" + cleanId + "' already exists.");
        }

        Membership membership = Membership.builder()
                .membershipId(cleanId)
                .fullName(fullName.trim())
                .secretCode(secretCode.trim())
                .plan(plan != null && !plan.trim().isEmpty() ? plan.trim() : "Standard Gold")
                .expiryDate(expiryDate != null ? expiryDate : LocalDate.now().plusYears(1))
                .registered(false)
                .universalDemo(false)
                .build();

        return membershipRepository.save(membership);
    }

    public Membership updateMembershipPlan(String membershipId, String newPlan, LocalDate newExpiryDate) {
        Membership membership = membershipRepository.findByMembershipId(membershipId)
                .orElseThrow(() -> new RuntimeException("Membership not found with ID: " + membershipId));

        if (newPlan != null && !newPlan.trim().isEmpty()) {
            membership.setPlan(newPlan.trim());
        }
        if (newExpiryDate != null) {
            membership.setExpiryDate(newExpiryDate);
        }

        return membershipRepository.save(membership);
    }

    public void deleteMembership(String id) {
        Membership membership = membershipRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Membership not found with ID: " + id));

        if (membership.isUniversalDemo()) {
            throw new RuntimeException("The Universal Demo Membership cannot be deleted.");
        }

        membershipRepository.delete(membership);
    }

    public long getTotalMembershipsCount() {
        return membershipRepository.count();
    }

    public long getRegisteredMembersCount() {
        return membershipRepository.findAll().stream()
                .filter(Membership::isRegistered)
                .count();
    }

    /**
     * Validates and claims a gym membership during registration.
     */
    public Membership validateAndClaimMembership(String membershipId, String fullName, String secretCode, String username) {
        if (membershipId == null || membershipId.trim().isEmpty()) {
            throw new RuntimeException("Membership ID is required. Ask your gym front desk if you don't have one.");
        }

        String cleanId = membershipId.trim().toUpperCase();
        Membership membership = membershipRepository.findByMembershipId(cleanId)
                .orElseThrow(() -> new RuntimeException("Membership ID '" + cleanId + "' not found in gym records."));

        // Check if non-universal membership was already registered
        if (!membership.isUniversalDemo() && membership.isRegistered()) {
            throw new RuntimeException("Membership ID '" + cleanId + "' is already registered to user '" + membership.getRegisteredUsername() + "'.");
        }

        // Check if membership is expired
        if (membership.getExpiryDate() != null && membership.getExpiryDate().isBefore(LocalDate.now())) {
            throw new RuntimeException("Your gym membership expired on " + membership.getExpiryDate() + ". Please renew at reception.");
        }

        // Validate Full Name (case-insensitive)
        if (fullName == null || !membership.getFullName().trim().equalsIgnoreCase(fullName.trim())) {
            throw new RuntimeException("Full Name does not match the registered name for Membership ID " + cleanId);
        }

        // Validate Secret Code (exact match)
        if (secretCode == null || !membership.getSecretCode().trim().equals(secretCode.trim())) {
            throw new RuntimeException("Incorrect Secret Code for Membership ID " + cleanId);
        }

        // If not universal demo, mark as registered
        if (!membership.isUniversalDemo()) {
            membership.setRegistered(true);
            membership.setRegisteredUsername(username);
            membershipRepository.save(membership);
        }

        return membership;
    }
}
