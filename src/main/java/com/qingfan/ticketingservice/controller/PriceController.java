package com.qingfan.ticketingservice.controller;

import com.qingfan.ticketingservice.domain.Event;
import com.qingfan.ticketingservice.domain.Price;
import com.qingfan.ticketingservice.dto.PriceDto;
import com.qingfan.ticketingservice.repository.EventRepository;
import com.qingfan.ticketingservice.repository.PriceRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/prices")
public class PriceController {

    @Autowired
    private PriceRepository priceRepository;

    @Autowired
    private EventRepository eventRepository;

    @PostMapping
    public ResponseEntity<Price> createPrice(@RequestBody PriceDto dto) {

        Event event = eventRepository.findById(dto.getEventId())
                .orElseThrow(() -> new RuntimeException("Event not found"));

        Price price = Price.builder()
                .event(event)
                .tierName(dto.getTierName())
                .amount(dto.getAmount())
                .currency(dto.getCurrency())
                .tiered(dto.getTiered())
                .build();

        Price saved = priceRepository.save(price);
        return ResponseEntity.ok(saved);

    }

    @GetMapping("/event/{eventId}")
    public ResponseEntity<List<Price>> getPricesByEvent(@PathVariable String eventId) {
        return ResponseEntity.ok(priceRepository.findByEventId(eventId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Price> getPrice(@PathVariable String id) {
        Price price = priceRepository.findById(id).orElseThrow(() -> new RuntimeException("Price not found"));
        return ResponseEntity.ok(price);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        priceRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }


}
