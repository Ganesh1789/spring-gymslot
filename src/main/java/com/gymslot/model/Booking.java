package com.gymslot.model;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.DocumentReference;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Document(collection = "bookings")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Booking {
    @Id
    private String id;

    @DocumentReference
    private User user;

    @DocumentReference
    private Slot slot;

    private LocalDate bookingDate;

    private String workoutType;

    private String notes;

    @Builder.Default
    private LocalDateTime bookedAt = LocalDateTime.now();
}