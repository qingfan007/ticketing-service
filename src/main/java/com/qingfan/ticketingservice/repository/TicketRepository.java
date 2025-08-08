package com.qingfan.ticketingservice.repository;

import com.qingfan.ticketingservice.domain.Ticket;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface TicketRepository extends JpaRepository<Ticket, String> {

    Optional<Ticket> findByTicketHash(String ticketHash);

    Optional<Ticket> findFirstByOrderIdAndPriceId(String orderId, String priceId);
}
