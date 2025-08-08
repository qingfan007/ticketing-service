package com.qingfan.ticketingservice.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Price {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @ManyToOne
    private Event event;

    private String tierName; // e.g., "VIP", "Standard"

    private BigDecimal amount;

    private String currency; // e.g., USD

    private boolean tiered; // check if it is tiered price

}
