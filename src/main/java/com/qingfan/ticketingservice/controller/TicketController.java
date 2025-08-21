package com.qingfan.ticketingservice.controller;

import com.qingfan.ticketingservice.domain.Ticket;
import com.qingfan.ticketingservice.dto.GenerateTicketResponseDto;
import com.qingfan.ticketingservice.service.TicketService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/tickets")
public class TicketController {

    @Autowired
    private TicketService ticketService;

    @PostMapping("/generate")
    public ResponseEntity<GenerateTicketResponseDto> generate(
            @RequestParam String orderId,
            @RequestParam String priceId) {

        Ticket ticket = ticketService.generateTicket(orderId, priceId);
        GenerateTicketResponseDto dto = GenerateTicketResponseDto.builder()
                .ticketHash(ticket.getTicketHash())
                .status(ticket.getStatus())
                .createdAt(ticket.getCreatedAt())
                .orderId(ticket.getOrder().getId())
                .priceId(ticket.getPrice().getId())
                .build();

        return ResponseEntity.ok(dto);
    }

    @GetMapping("/{hash}")
    public ResponseEntity<GenerateTicketResponseDto> getByHash(@PathVariable("hash") String hash) {
        Ticket ticket = ticketService.getByHash(hash);
        GenerateTicketResponseDto dto = GenerateTicketResponseDto.builder()
                .ticketHash(ticket.getTicketHash())
                .status(ticket.getStatus())
                .createdAt(ticket.getCreatedAt())
                .orderId(ticket.getOrder().getId())
                .priceId(ticket.getPrice().getId())
                .build();

        return ResponseEntity.ok(dto);
    }

    @GetMapping
    public ResponseEntity<GenerateTicketResponseDto> getByOrderId(@RequestParam String orderId,
                                                                  @RequestParam String priceId) {
        Ticket ticket = ticketService.getByOrderIdAndPriceId(orderId, priceId);
        GenerateTicketResponseDto dto = GenerateTicketResponseDto.builder()
                .ticketHash(ticket.getTicketHash())
                .status(ticket.getStatus())
                .createdAt(ticket.getCreatedAt())
                .orderId(ticket.getOrder().getId())
                .priceId(ticket.getPrice().getId())
                .build();

        return ResponseEntity.ok(dto);
    }


}
