package com.qingfan.ticketingservice.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class CreateOrderRequest {
    private String eventId;
    private String userEmail;
    private String priceId;
//    private BigDecimal amount;
//    private String currency;
}
