package com.gymslot.model;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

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

    // Member Reference Details
    private String userId;
    private String memberName;
    private String memberId;

    // Slot Information
    private String slotName;
    private String slotTimeRange;

    private LocalDate bookingDate;
    private String workoutType;
    private String notes;

    @Builder.Default
    private String status = "CONFIRMED"; // CONFIRMED, ATTENDED, CANCELLED

    @Builder.Default
    private LocalDateTime bookedAt = LocalDateTime.now();
}