package com.gymslot.model;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Document(collection = "memberships")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Membership {
    @Id
    private String id;

    @Indexed(unique = true)
    private String membershipId;

    private String fullName;

    private String secretCode;

    private String plan;

    private LocalDate expiryDate;

    @Builder.Default
    private boolean registered = false;

    private String registeredUsername;

    @Builder.Default
    private boolean universalDemo = false;

    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();
}
