package com.gymslot.model;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Document(collection = "attendance")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Attendance {
    @Id
    private String id;

    private String userId;
    private String memberName;
    private String membershipId;
    private String slotName;
    private LocalDate date;

    @Builder.Default
    private LocalDateTime checkInTime = LocalDateTime.now();

    @Builder.Default
    private String status = "PRESENT"; // PRESENT, ABSENT, WALK_IN
}
