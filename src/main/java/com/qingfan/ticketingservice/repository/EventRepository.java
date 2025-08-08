package com.qingfan.ticketingservice.repository;

import com.qingfan.ticketingservice.domain.Event;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EventRepository extends JpaRepository<Event, String> {
}

