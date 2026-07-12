package com.gymslot.service;

import com.gymslot.model.Booking;
import com.gymslot.model.Slot;
import com.gymslot.model.User;
import com.gymslot.repository.BookingRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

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

        if (bookingRepository.existsByUserAndSlot_NameAndBookingDate(user, slotName, bookingDate)) {
            throw new RuntimeException("You have already booked the slot '" + slotName + "' for " + bookingDate);
        }

        Slot slot = slotService.findByName(slotName);

        long bookedCount = bookingRepository.countBySlotAndBookingDate(slot, bookingDate);
        if (bookedCount >= slot.getCapacity()) {
            throw new RuntimeException("The slot '" + slotName + "' is fully booked for " + bookingDate + " (Capacity: " + slot.getCapacity() + ")");
        }

        Booking booking = new Booking();
        booking.setUser(user);
        booking.setSlot(slot);
        booking.setBookingDate(bookingDate);
        booking.setWorkoutType(workoutType);
        booking.setNotes(notes);

        return bookingRepository.save(booking);
    }

    public void cancelBooking(String bookingId, User user) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Booking not found"));

        if (!booking.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("You are not authorized to cancel this booking");
        }

        bookingRepository.delete(booking);
    }

    public List<Booking> getUserBookings(User user) {
        return bookingRepository.findByUser(user);
    }
}