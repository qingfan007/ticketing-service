package com.qingfan.ticketingservice.service;

import com.qingfan.ticketingservice.domain.Event;
import com.qingfan.ticketingservice.domain.Order;
import com.qingfan.ticketingservice.domain.Price;
import com.qingfan.ticketingservice.domain.enums.OrderStatus;
import com.qingfan.ticketingservice.repository.EventRepository;
import com.qingfan.ticketingservice.repository.OrderRepository;
import com.qingfan.ticketingservice.repository.PriceRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;

@Service
public class OrderService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private EventRepository eventRepository;

    @Autowired
    private PriceRepository priceRepository;

    public Order createOrder(String eventId, String userEmail, String priceId) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new IllegalArgumentException("Event not found!"));
        Price price = priceRepository.findById(priceId)
                .orElseThrow(() -> new IllegalArgumentException("Price not found!"));
        Order order = Order.builder()
                .userEmail(userEmail)
                .event(event)
                .status(OrderStatus.CREATED)
                .createdAt(OffsetDateTime.now())
                .price(price)
                .build();

        return orderRepository.save(order);
    }

    @Transactional
    public Order markPaid(String orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found!"));
        if (order.getStatus() != OrderStatus.CREATED) {
            throw new IllegalStateException("Order not in CREATED state!");
        }
        order.setStatus(OrderStatus.PAID);
        return orderRepository.save(order);

    }

    public Order getById(String orderId) {
        return orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found!"));
    }

}
