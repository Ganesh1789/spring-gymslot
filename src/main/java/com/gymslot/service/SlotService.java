package com.gymslot.service;

import com.gymslot.model.Slot;
import com.gymslot.repository.SlotRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;

@Service
public class SlotService {
    private final SlotRepository slotRepository;

    @Autowired
    public SlotService(SlotRepository slotRepository) {
        this.slotRepository = slotRepository;
    }

    @PostConstruct
    public void initSlots() {
        if (slotRepository.count() == 0) {
            List<Slot> defaultSlots = Arrays.asList(
                    Slot.builder().name("Morning").timeRange("6 AM - 8 AM").capacity(20).build(),
                    Slot.builder().name("Afternoon").timeRange("12 PM - 2 PM").capacity(18).build(),
                    Slot.builder().name("Evening").timeRange("6 PM - 8 PM").capacity(20).build(),
                    Slot.builder().name("Night").timeRange("9 PM - 10 PM").capacity(15).build(),
                    Slot.builder().name("Late Night").timeRange("10 PM - 11 PM").capacity(10).build()
            );
            slotRepository.saveAll(defaultSlots);
        }
    }

    public List<Slot> getAllSlots() {
        return slotRepository.findAll();
    }

    public Slot findByName(String name) {
        return slotRepository.findByName(name)
                .orElseThrow(() -> new RuntimeException("Slot '" + name + "' not found"));
    }

    public Slot createSlot(String name, String timeRange, Integer capacity) {
        if (name == null || name.trim().isEmpty()) {
            throw new RuntimeException("Slot name is required");
        }
        if (timeRange == null || timeRange.trim().isEmpty()) {
            throw new RuntimeException("Time range is required (e.g. '5 AM - 7 AM')");
        }
        if (capacity == null || capacity < 1) {
            throw new RuntimeException("Capacity must be at least 1");
        }

        if (slotRepository.findByName(name.trim()).isPresent()) {
            throw new RuntimeException("A slot named '" + name.trim() + "' already exists.");
        }

        Slot slot = Slot.builder()
                .name(name.trim())
                .timeRange(timeRange.trim())
                .capacity(capacity)
                .build();

        return slotRepository.save(slot);
    }

    public Slot updateSlotCapacity(String slotId, Integer newCapacity) {
        Slot slot = slotRepository.findById(slotId)
                .orElseThrow(() -> new RuntimeException("Slot not found with ID: " + slotId));

        if (newCapacity == null || newCapacity < 1) {
            throw new RuntimeException("Capacity must be at least 1");
        }

        slot.setCapacity(newCapacity);
        return slotRepository.save(slot);
    }

    public void deleteSlot(String slotId) {
        Slot slot = slotRepository.findById(slotId)
                .orElseThrow(() -> new RuntimeException("Slot not found with ID: " + slotId));
        slotRepository.delete(slot);
    }

    public int getTotalDailyCapacity() {
        return slotRepository.findAll().stream()
                .mapToInt(Slot::getCapacity)
                .sum();
    }
}