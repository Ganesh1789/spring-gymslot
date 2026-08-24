package com.gymslot.repository;

import com.gymslot.model.Booking;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface BookingRepository extends MongoRepository<Booking, String> {

    List<Booking> findByUserId(String userId);

    List<Booking> findByUserIdOrderByBookingDateDesc(String userId);

    List<Booking> findAllByOrderByBookingDateDesc();

    List<Booking> findByBookingDate(LocalDate bookingDate);

    boolean existsByUserIdAndBookingDate(String userId, LocalDate bookingDate);

    boolean existsByUserIdAndSlotNameAndBookingDate(String userId, String slotName, LocalDate bookingDate);

    long countBySlotNameAndBookingDate(String slotName, LocalDate bookingDate);

    long countByBookingDate(LocalDate bookingDate);
}