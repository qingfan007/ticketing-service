package com.qingfan.ticketingservice.repository;

import com.qingfan.ticketingservice.domain.Price;
import com.qingfan.ticketingservice.domain.Ticket;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PriceRepository extends JpaRepository<Price, String> {
    List<Price> findByEventId(String eventId);
}
