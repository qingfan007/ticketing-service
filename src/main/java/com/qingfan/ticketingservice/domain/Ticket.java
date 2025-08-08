package com.qingfan.ticketingservice.domain;

import com.qingfan.ticketingservice.domain.enums.TicketStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Ticket {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @ManyToOne
    private Order order;

    private String ticketHash;

    @Enumerated(EnumType.STRING)
    private TicketStatus status;

    private OffsetDateTime createdAt;

    @ManyToOne
    private Price price;
}
