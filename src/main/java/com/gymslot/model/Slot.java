package com.gymslot.model;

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

    private Integer capacity;

    // Custom constructor
    public Slot(String name, String timeRange, Integer capacity) {
        this.name = name;
        this.timeRange = timeRange;
        this.capacity = capacity;
    }
}