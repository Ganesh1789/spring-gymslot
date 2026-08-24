package com.gymslot.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SlotViewDto {
    private String name;
    private String timeRange;
    private int capacity;
    private long bookedCount;
    private int percentage;
    private String badgeClass;
    private String badgeText;
    private String fillClass;
}
