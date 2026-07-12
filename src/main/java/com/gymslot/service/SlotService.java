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
                    Slot.builder().name("Evening").timeRange("6 PM - 8 PM").capacity(20).build(),
                    Slot.builder().name("Night").timeRange("9 PM - 10 PM").capacity(15).build()
            );
            slotRepository.saveAll(defaultSlots);
        }
    }

    public List<Slot> getAllSlots() {
        return slotRepository.findAll();
    }

    public Slot findByName(String name) {
        return slotRepository.findByName(name)
                .orElseThrow(() -> new RuntimeException("Slot not found"));
    }
}