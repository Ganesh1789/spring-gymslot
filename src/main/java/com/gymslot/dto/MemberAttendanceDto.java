package com.gymslot.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MemberAttendanceDto {
    private String userId;
    private String username;
    private String fullName;
    private String email;
    private String membershipId;
    private String membershipPlan;
    private long totalAttendanceCount;
    private LocalDateTime lastCheckInTime;
    private String lastCheckInFormatted;
    private boolean checkedInToday;
    private String todayStatusText;
    private String todayStatusBadgeClass;
}
