package com.qingfan.ticketingservice.dto;

import com.qingfan.ticketingservice.domain.enums.TicketStatus;
import lombok.Builder;
import lombok.Data;

import java.time.OffsetDateTime;

@Data
@Builder
public class GenerateTicketResponseDto {
    private String ticketHash;
    private TicketStatus status;
    private OffsetDateTime createdAt;
    private String orderId;
    private String priceId;
}
