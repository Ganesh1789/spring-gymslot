package com.gymslot.repository;

import com.gymslot.model.Booking;
import com.gymslot.model.User;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface BookingRepository extends MongoRepository<Booking, String> {
    List<Booking> findByUser(User user);
    boolean existsByUserAndSlot_NameAndBookingDate(User user, String slotName, LocalDate bookingDate);
    long countBySlotAndBookingDate(com.gymslot.model.Slot slot, LocalDate bookingDate);
}