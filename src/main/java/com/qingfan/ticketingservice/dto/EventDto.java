package com.qingfan.ticketingservice.dto;

import com.qingfan.ticketingservice.domain.enums.EventStatus;
import com.qingfan.ticketingservice.domain.enums.RefundPolicy;
import lombok.Data;

import java.time.OffsetDateTime;

@Data
public class EventDto {
    private String name;
    private String description;
    private EventStatus status;
    private OffsetDateTime startTime;
    private OffsetDateTime endTime;
    private String location;
    private Integer minAge;
    private RefundPolicy refundPolicy;
}
