package com.gymslot.service;

import com.gymslot.dto.MemberAttendanceDto;
import com.gymslot.model.Attendance;
import com.gymslot.model.Booking;
import com.gymslot.model.Membership;
import com.gymslot.model.User;
import com.gymslot.repository.AttendanceRepository;
import com.gymslot.repository.BookingRepository;
import com.gymslot.repository.MembershipRepository;
import com.gymslot.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class AttendanceService {

    private final AttendanceRepository attendanceRepository;
    private final BookingRepository bookingRepository;
    private final UserRepository userRepository;
    private final MembershipRepository membershipRepository;

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("MMM dd, yyyy HH:mm");

    @Autowired
    public AttendanceService(AttendanceRepository attendanceRepository,
                             BookingRepository bookingRepository,
                             UserRepository userRepository,
                             MembershipRepository membershipRepository) {
        this.attendanceRepository = attendanceRepository;
        this.bookingRepository = bookingRepository;
        this.userRepository = userRepository;
        this.membershipRepository = membershipRepository;
    }

    /**
     * Mark attendance from a booked reservation session.
     */
    public Attendance checkInFromBooking(String bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Booking record not found"));

        booking.setStatus("ATTENDED");
        bookingRepository.save(booking);

        Attendance attendance = Attendance.builder()
                .userId(booking.getUserId())
                .memberName(booking.getMemberName() != null ? booking.getMemberName() : "Member")
                .membershipId(booking.getMemberId() != null ? booking.getMemberId() : "N/A")
                .slotName(booking.getSlotName())
                .date(booking.getBookingDate() != null ? booking.getBookingDate() : LocalDate.now())
                .checkInTime(LocalDateTime.now())
                .status("PRESENT")
                .build();

        return attendanceRepository.save(attendance);
    }

    /**
     * Manual 1-click Check-in for any registered member.
     */
    public Attendance checkInMemberDirectly(String userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with ID: " + userId));

        Attendance attendance = Attendance.builder()
                .userId(user.getId())
                .memberName(user.getFullName() != null ? user.getFullName() : user.getUsername())
                .membershipId(user.getMembershipId() != null ? user.getMembershipId() : "MEM-" + user.getUsername())
                .slotName("Direct Check-in")
                .date(LocalDate.now())
                .checkInTime(LocalDateTime.now())
                .status("PRESENT")
                .build();

        return attendanceRepository.save(attendance);
    }

    /**
     * Record walk-in gym attendance at reception.
     */
    public Attendance checkInWalkIn(String membershipId) {
        if (membershipId == null || membershipId.trim().isEmpty()) {
            throw new RuntimeException("Membership ID is required for walk-in check-in.");
        }

        String cleanId = membershipId.trim().toUpperCase();
        Membership membership = membershipRepository.findByMembershipId(cleanId)
                .orElseThrow(() -> new RuntimeException("Membership ID '" + cleanId + "' not found in gym records."));

        if (membership.getExpiryDate() != null && membership.getExpiryDate().isBefore(LocalDate.now())) {
            throw new RuntimeException("Cannot check in: Membership expired on " + membership.getExpiryDate());
        }

        Attendance attendance = Attendance.builder()
                .userId(membership.getRegisteredUsername() != null ? membership.getRegisteredUsername() : "WALK_IN")
                .memberName(membership.getFullName())
                .membershipId(membership.getMembershipId())
                .slotName("Walk-in Session")
                .date(LocalDate.now())
                .checkInTime(LocalDateTime.now())
                .status("WALK_IN")
                .build();

        return attendanceRepository.save(attendance);
    }

    public List<Attendance> getTodayAttendance() {
        return attendanceRepository.findByDateOrderByCheckInTimeDesc(LocalDate.now());
    }

    public List<Attendance> getAllAttendanceHistory() {
        return attendanceRepository.findAllByOrderByCheckInTimeDesc();
    }

    public long getTodayAttendanceCount() {
        return attendanceRepository.countByDate(LocalDate.now());
    }

    public long getAllTimeAttendanceCount() {
        return attendanceRepository.count();
    }

    /**
     * Aggregates live attendance metrics for every registered user.
     */
    public List<MemberAttendanceDto> getMemberAttendanceSummaries() {
        List<User> users = userRepository.findAll();
        List<MemberAttendanceDto> summaries = new ArrayList<>();
        LocalDate today = LocalDate.now();

        for (User user : users) {
            List<Attendance> userAttendances = attendanceRepository.findByUserIdOrderByCheckInTimeDesc(user.getId());
            long count = userAttendances.size();

            // Also check if membershipId was used in walk-in attendances
            if (user.getMembershipId() != null) {
                long memCount = attendanceRepository.countByMembershipId(user.getMembershipId());
                if (memCount > count) {
                    count = memCount;
                }
            }

            LocalDateTime lastCheckIn = userAttendances.isEmpty() ? null : userAttendances.get(0).getCheckInTime();
            String formattedLastCheckIn = lastCheckIn != null ? lastCheckIn.format(FORMATTER) : "No visits recorded";

            boolean checkedInToday = userAttendances.stream()
                    .anyMatch(a -> a.getDate() != null && a.getDate().equals(today));

            String statusText;
            String badgeClass;

            if (checkedInToday) {
                statusText = "✅ Present Today";
                badgeClass = "badge-available";
            } else if (bookingRepository.existsByUserIdAndBookingDate(user.getId(), today)) {
                statusText = "📅 Reserved for Today";
                badgeClass = "badge-filling";
            } else {
                statusText = "— Not Checked In";
                badgeClass = "badge-full";
            }

            summaries.add(MemberAttendanceDto.builder()
                    .userId(user.getId())
                    .username(user.getUsername())
                    .fullName(user.getFullName() != null ? user.getFullName() : user.getUsername())
                    .email(user.getEmail())
                    .membershipId(user.getMembershipId() != null ? user.getMembershipId() : "N/A")
                    .membershipPlan(user.getMembershipPlan() != null ? user.getMembershipPlan() : "Standard")
                    .totalAttendanceCount(count)
                    .lastCheckInTime(lastCheckIn)
                    .lastCheckInFormatted(formattedLastCheckIn)
                    .checkedInToday(checkedInToday)
                    .todayStatusText(statusText)
                    .todayStatusBadgeClass(badgeClass)
                    .build());
        }

        return summaries;
    }
}
