package com.qingfan.ticketingservice.controller;

import com.qingfan.ticketingservice.domain.Event;
import com.qingfan.ticketingservice.dto.EventDto;
import com.qingfan.ticketingservice.repository.EventRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/events")
public class EventController {

    @Autowired
    private EventRepository eventRepository;

    @PostMapping
    public ResponseEntity<Event> create(@RequestBody EventDto dto) {
        Event e = Event.builder()
                .name(dto.getName())
                .description(dto.getDescription())
                .status(dto.getStatus())
                .startTime(dto.getStartTime())
                .endTime(dto.getEndTime())
                .location(dto.getLocation())
                .minAge(dto.getMinAge())
                .refundPolicy(dto.getRefundPolicy())
                .build();

        Event saved = eventRepository.save(e);
        return ResponseEntity.ok().body(saved);

    }

    @GetMapping("/{id}")
    public ResponseEntity<Event> get(@PathVariable String id) {
        return eventRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

}
