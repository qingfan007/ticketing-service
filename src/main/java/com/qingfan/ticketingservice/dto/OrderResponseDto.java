package com.qingfan.ticketingservice.dto;

import com.qingfan.ticketingservice.domain.enums.OrderStatus;
import lombok.Builder;
import lombok.Data;

import java.time.OffsetDateTime;

@Data
@Builder
public class OrderResponseDto {
    private String id;
    private String userEmail;
    private OrderStatus status;
    private OffsetDateTime createdAt;
    private String eventId;
    private String priceId;
}
