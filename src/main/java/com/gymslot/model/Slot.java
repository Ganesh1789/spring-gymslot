package com.gymslot.model;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.index.Indexed;

@Document(collection = "slots")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Slot {
    @Id
    private String id;

    @Indexed(unique = true)
    private String name;

    private String timeRange;

    @Builder.Default
    private Integer capacity = 20;

    // Null-safe getter
    public Integer getCapacity() {
        return capacity != null ? capacity : 20;
    }

    // Custom constructor
    public Slot(String name, String timeRange, Integer capacity) {
        this.name = name;
        this.timeRange = timeRange;
        this.capacity = capacity != null ? capacity : 20;
    }
}