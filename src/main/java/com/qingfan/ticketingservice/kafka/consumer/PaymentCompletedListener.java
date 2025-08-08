package com.qingfan.ticketingservice.kafka.consumer;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.qingfan.ticketingservice.domain.Ticket;
import com.qingfan.ticketingservice.kafka.KafkaTopics;
import com.qingfan.ticketingservice.kafka.producer.TicketCreatedProducer;
import com.qingfan.ticketingservice.repository.TicketRepository;
import com.qingfan.ticketingservice.service.OrderService;
import com.qingfan.ticketingservice.service.TicketService;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class PaymentCompletedListener {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Autowired
    private OrderService orderService;

    @Autowired
    private TicketService ticketService;

    @Autowired
    private TicketCreatedProducer ticketCreatedProducer;

    @Autowired
    private TicketRepository ticketRepository;

    @KafkaListener(topics = KafkaTopics.PAYMENT_COMPLETED, groupId = "ticketing-group")
    @Transactional
    public void onMessage(String raw) {

        try {
            JsonNode node = objectMapper.readTree(raw);
            String orderId = node.get("orderId").asText();
            String userEmail = node.get("userEmail").asText();
            String priceId = node.get("metadata").has("priceId") ?
                    node.get("metadata").get("priceId").asText() : null;

            // checkout the ticket has beed generated
            Optional<Ticket> existingTicket = ticketRepository.findFirstByOrderIdAndPriceId(orderId, priceId);
            if (existingTicket.isPresent()) {
                return;
            }

            // 1. mark order to be paid
            orderService.markPaid(orderId);

            // 2. generate ticket
            Ticket ticket = ticketService.generateTicket(orderId, priceId);

            // 3. publish ticket_created event
            ticketCreatedProducer.publish(ticket);

        } catch (Exception e) {
            throw new RuntimeException("failed to process payment-completed message", e);
        }

    }

}
