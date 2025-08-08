package com.qingfan.ticketingservice.domain;

import com.qingfan.ticketingservice.domain.enums.EventStatus;
import com.qingfan.ticketingservice.domain.enums.RefundPolicy;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Event {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    private String name;
    private String description;

    @Enumerated(EnumType.STRING)
    private EventStatus status; // DRAFT, PUBLISHED, ACTIVE

    private OffsetDateTime startTime;
    private OffsetDateTime endTime;

    private String location;
    private Integer minAge; // age restriction

    @Enumerated(EnumType.STRING)
    private RefundPolicy refundPolicy;


}
