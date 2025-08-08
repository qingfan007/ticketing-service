package com.qingfan.ticketingservice.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.qingfan.ticketingservice.domain.Price;
import com.qingfan.ticketingservice.kafka.KafkaTopics;
import com.qingfan.ticketingservice.repository.PriceRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/debug/kafka")
public class KafkaDebugController {

    @Autowired
    private KafkaTemplate<String, String> kafkaTemplate;

    @Autowired
    private PriceRepository priceRepository;

    @PostMapping("/send-payment")
    public ResponseEntity<String> sendMockPayment(@RequestParam String orderId,
                                                  @RequestParam String userEmail,
                                                  @RequestParam String priceId) throws Exception {

        Price price = priceRepository.findById(priceId).orElseThrow(() -> new RuntimeException("Price not found"));

        Map<String, Object> payload = Map.of(
                "orderId", orderId,
                "userEmail", userEmail,
                "paymentIntentId", "pi_mock_" + System.currentTimeMillis(),
                "amount", price.getAmount(),
                "currency", price.getCurrency(),
                "metadata", Map.of("priceId", priceId)
        );

        String json = new ObjectMapper().writeValueAsString(payload);
        kafkaTemplate.send(KafkaTopics.PAYMENT_COMPLETED, orderId, json);
        return ResponseEntity.ok("mock payment event sent");

    }

}
