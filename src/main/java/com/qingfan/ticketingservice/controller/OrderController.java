package com.qingfan.ticketingservice.controller;

import com.qingfan.ticketingservice.domain.Order;
import com.qingfan.ticketingservice.dto.CreateOrderRequest;
import com.qingfan.ticketingservice.dto.OrderResponseDto;
import com.qingfan.ticketingservice.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/orders")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @PostMapping
    public ResponseEntity<OrderResponseDto> create(@RequestBody CreateOrderRequest req) {
        Order order = orderService.createOrder(req.getEventId(), req.getUserEmail(),
                req.getPriceId());
        OrderResponseDto dto = OrderResponseDto.builder()
                .id(order.getId())
                .userEmail(order.getUserEmail())
                .status(order.getStatus())
                .createdAt(order.getCreatedAt())
                .priceId(order.getPrice().getId())
                .eventId(order.getEvent().getId())
                .build();

        return ResponseEntity.ok(dto);

    }

    @PostMapping("/{id}/pay")
    public ResponseEntity<OrderResponseDto> pay(@PathVariable String id) {
        Order updated = orderService.markPaid(id);
        OrderResponseDto dto = OrderResponseDto.builder()
                .id(updated.getId())
                .userEmail(updated.getUserEmail())
                .status(updated.getStatus())
                .createdAt(updated.getCreatedAt())
                .priceId(updated.getPrice().getId())
                .eventId(updated.getEvent().getId())
                .build();

        return ResponseEntity.ok(dto);

    }

    @GetMapping("/{id}")
    public ResponseEntity<OrderResponseDto> get(@PathVariable String id) {
        Order order = orderService.getById(id);
        OrderResponseDto dto = OrderResponseDto.builder()
                .id(order.getId())
                .userEmail(order.getUserEmail())
                .status(order.getStatus())
                .createdAt(order.getCreatedAt())
                .priceId(order.getPrice().getId())
                .eventId(order.getEvent().getId())
                .build();

        return ResponseEntity.ok(dto);

    }


}
