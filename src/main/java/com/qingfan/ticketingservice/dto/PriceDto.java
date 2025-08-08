package com.qingfan.ticketingservice.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class PriceDto {

    private String eventId;
    private String tierName;
    private BigDecimal amount;
    private String currency;
    private Boolean tiered;

}
