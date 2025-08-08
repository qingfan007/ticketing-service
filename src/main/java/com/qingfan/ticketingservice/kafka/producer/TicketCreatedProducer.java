package com.qingfan.ticketingservice.kafka.producer;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.qingfan.ticketingservice.domain.Ticket;
import com.qingfan.ticketingservice.kafka.KafkaTopics;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
public class TicketCreatedProducer {

    @Autowired
    private KafkaTemplate<String, String> kafkaTemplate;

    public void publish(Ticket ticket) throws Exception {
        Map<String, Object> payload = Map.of(
                "ticketHash", ticket.getTicketHash(),
                "orderId", ticket.getOrder().getId(),
                "priceId", ticket.getPrice().getId(),
                "status", ticket.getStatus().name(),
                "userEmail", ticket.getOrder().getUserEmail(),
                "createdAt", ticket.getCreatedAt().toString()
        );

        String json = new ObjectMapper().writeValueAsString(payload);
        kafkaTemplate.send(KafkaTopics.TICKET_CREATED, ticket.getTicketHash(), json);

    }


}
