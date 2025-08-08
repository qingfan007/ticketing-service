package com.qingfan.ticketingservice.repository;

import com.qingfan.ticketingservice.domain.Order;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository extends JpaRepository<Order, String> {
}
