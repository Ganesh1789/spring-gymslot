package com.gymslot.service;

import com.gymslot.model.Booking;
import com.gymslot.model.Slot;
import com.gymslot.model.User;
import com.gymslot.repository.BookingRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class BookingService {
    private final BookingRepository bookingRepository;
    private final SlotService slotService;

    @Autowired
    public BookingService(BookingRepository bookingRepository, SlotService slotService) {
        this.bookingRepository = bookingRepository;
        this.slotService = slotService;
    }

    public Booking bookSlot(User user, String slotName, LocalDate bookingDate, String workoutType, String notes) {
        if (bookingDate == null) {
            throw new RuntimeException("Booking date is required");
        }
        if (bookingDate.isBefore(LocalDate.now())) {
            throw new RuntimeException("Cannot book a slot for a past date");
        }
        if (bookingDate.isAfter(LocalDate.now().plusDays(7))) {
            throw new RuntimeException("Cannot book a slot more than 7 days in advance");
        }

        // STRICT 1 BOOKING PER DAY ENFORCEMENT
        if (bookingRepository.existsByUserIdAndBookingDate(user.getId(), bookingDate)) {
            throw new RuntimeException("Daily limit reached: You already have a reserved workout slot on " + bookingDate + ". Only 1 reservation is allowed per day.");
        }

        Slot slot = slotService.findByName(slotName);

        long bookedCount = bookingRepository.countBySlotNameAndBookingDate(slotName, bookingDate);
        int cap = (slot.getCapacity() != null && slot.getCapacity() > 0) ? slot.getCapacity() : 20;
        if (bookedCount >= cap) {
            throw new RuntimeException("The slot '" + slotName + "' is fully booked for " + bookingDate + " (Capacity: " + cap + ")");
        }

        Booking booking = new Booking();
        booking.setUserId(user.getId());
        booking.setMemberName(user.getFullName() != null ? user.getFullName() : user.getUsername());
        booking.setMemberId(user.getMembershipId() != null ? user.getMembershipId() : "MEM-" + user.getUsername());
        booking.setSlotName(slotName);
        booking.setSlotTimeRange(slot.getTimeRange());
        booking.setBookingDate(bookingDate);
        booking.setWorkoutType(workoutType);
        booking.setNotes(notes);
        booking.setStatus("CONFIRMED");

        return bookingRepository.save(booking);
    }

    public void cancelBooking(String bookingId, User user) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Booking not found"));

        if (!booking.getUserId().equals(user.getId())) {
            throw new RuntimeException("You are not authorized to cancel this booking");
        }

        booking.setStatus("CANCELLED");
        bookingRepository.delete(booking);
    }

    public void adminCancelBooking(String bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Booking not found"));
        bookingRepository.delete(booking);
    }

    public List<Booking> getUserBookings(User user) {
        return bookingRepository.findByUserIdOrderByBookingDateDesc(user.getId());
    }

    public List<Booking> getUpcomingBookings(User user) {
        LocalDate today = LocalDate.now();
        return bookingRepository.findByUserIdOrderByBookingDateDesc(user.getId()).stream()
                .filter(b -> b.getBookingDate() != null && !b.getBookingDate().isBefore(today))
                .collect(Collectors.toList());
    }

    public List<Booking> getPastBookings(User user) {
        LocalDate today = LocalDate.now();
        return bookingRepository.findByUserIdOrderByBookingDateDesc(user.getId()).stream()
                .filter(b -> b.getBookingDate() != null && b.getBookingDate().isBefore(today))
                .collect(Collectors.toList());
    }

    public List<Booking> getAllBookings() {
        return bookingRepository.findAllByOrderByBookingDateDesc();
    }

    public long getBookingCountForSlot(Slot slot, LocalDate date) {
        return bookingRepository.countBySlotNameAndBookingDate(slot.getName(), date);
    }

    public long getTodayTotalBookings() {
        return bookingRepository.countByBookingDate(LocalDate.now());
    }
}