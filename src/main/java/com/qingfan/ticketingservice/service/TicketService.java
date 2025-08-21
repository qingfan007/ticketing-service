package com.qingfan.ticketingservice.service;

import com.qingfan.ticketingservice.domain.Order;
import com.qingfan.ticketingservice.domain.Price;
import com.qingfan.ticketingservice.domain.Ticket;
import com.qingfan.ticketingservice.domain.enums.OrderStatus;
import com.qingfan.ticketingservice.domain.enums.TicketStatus;
import com.qingfan.ticketingservice.repository.OrderRepository;
import com.qingfan.ticketingservice.repository.PriceRepository;
import com.qingfan.ticketingservice.repository.TicketRepository;
import com.qingfan.ticketingservice.util.TicketHashGenerator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.util.Optional;

@Service
public class TicketService {

    @Autowired
    private TicketRepository ticketRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private PriceRepository priceRepository;

    public Ticket generateTicket(String orderId, String priceId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found!"));
        if (order.getStatus() != OrderStatus.PAID) {
            throw new IllegalArgumentException("Order is not paid!");
        }

        // checkout the ticket has beed generated
        Optional<Ticket> existingTicket = ticketRepository.findFirstByOrderIdAndPriceId(orderId, priceId);
        if (existingTicket.isPresent()) {
            return existingTicket.get();
        }

        Price price = priceRepository.findById(priceId)
                .orElseThrow(() -> new IllegalArgumentException("Price not found!"));

        Ticket ticket = Ticket.builder()
                .order(order)
                .price(price)
                .status(TicketStatus.GENERATED)
                .createdAt(OffsetDateTime.now())
                .build();

        // must persist to get ID for hash generation
        ticket = ticketRepository.save(ticket);
        String hash = TicketHashGenerator.generate(order.getId(), ticket.getId());
        ticket.setTicketHash(hash);

        return ticketRepository.save(ticket);

    }

    public Ticket getByHash(String ticketHash) {
        return ticketRepository.findByTicketHash(ticketHash)
                .orElseThrow(() -> new IllegalArgumentException("Ticket not found!"));
    }

    public Ticket getByOrderIdAndPriceId(String orderId, String priceId) {
        return ticketRepository.findFirstByOrderIdAndPriceId(orderId, priceId)
                .orElseThrow(() -> new IllegalArgumentException("Ticket not found!"));
    }

}
