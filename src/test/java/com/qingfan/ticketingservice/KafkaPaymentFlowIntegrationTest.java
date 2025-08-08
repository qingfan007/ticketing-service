package com.qingfan.ticketingservice;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.qingfan.ticketingservice.domain.Event;
import com.qingfan.ticketingservice.domain.Order;
import com.qingfan.ticketingservice.domain.Price;
import com.qingfan.ticketingservice.domain.Ticket;
import com.qingfan.ticketingservice.domain.enums.EventStatus;
import com.qingfan.ticketingservice.domain.enums.OrderStatus;
import com.qingfan.ticketingservice.domain.enums.RefundPolicy;
import com.qingfan.ticketingservice.domain.enums.TicketStatus;
import com.qingfan.ticketingservice.kafka.KafkaTopics;
import com.qingfan.ticketingservice.repository.EventRepository;
import com.qingfan.ticketingservice.repository.OrderRepository;
import com.qingfan.ticketingservice.repository.PriceRepository;
import com.qingfan.ticketingservice.repository.TicketRepository;
import com.qingfan.ticketingservice.service.OrderService;
import com.qingfan.ticketingservice.service.TicketService;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.awaitility.Awaitility;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.test.EmbeddedKafkaBroker;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.kafka.test.utils.KafkaTestUtils;
import org.springframework.test.annotation.DirtiesContext;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.OffsetDateTime;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(classes = TicketingServiceApplication.class)
@EmbeddedKafka(partitions = 1,
        topics = {KafkaTopics.PAYMENT_COMPLETED, KafkaTopics.TICKET_CREATED},
        brokerProperties = {
                "listeners=PLAINTEXT://localhost:9092",
                "port=9092"
        })
@DirtiesContext
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class KafkaPaymentFlowIntegrationTest {

    @Autowired
    private EmbeddedKafkaBroker embeddedKafka;

    @Autowired
    private KafkaTemplate<String, String> kafkaTemplate;

    @Autowired
    private EventRepository eventRepository;

    @Autowired
    private PriceRepository priceRepository;

    @Autowired
    private OrderService orderService;

    @Autowired
    private TicketService ticketService;

    @Autowired
    private TicketRepository ticketRepository;

    @Autowired
    private OrderRepository orderRepository;

    private final ObjectMapper objectMapper = new ObjectMapper();

    private Event testEvent;
    private Price testPrice;

    @BeforeAll
    void setupDomain() {
        // create an event
        testEvent = Event.builder()
                .name("Demo Concert")
                .description("Test event")
                .status(EventStatus.ACTIVE)
                .startTime(OffsetDateTime.now().plusDays(1))
                .endTime(OffsetDateTime.now().plusDays(2))
                .location("Online")
                .minAge(0)
                .refundPolicy(RefundPolicy.FULL)
                .build();
        testEvent = eventRepository.save(testEvent);
//        testEvent = eventRepository.findById("6885dc4e-53cd-4057-80a2-27f6810063f2").orElseThrow();

        // create price
        testPrice = Price.builder()
                .event(testEvent)
                .tierName("Standard")
                .amount(new BigDecimal("50.00"))
                .currency("USD")
                .tiered(false)
                .build();
        testPrice = priceRepository.save(testPrice);
//        testPrice = priceRepository.findById("2daf713a-74cb-4ced-aa96-098a9f013dbd").orElseThrow();

    }

    @Test
    public void testPaymentToTicketEndToEndFlow() throws Exception {
        // 1. create order via service(status CREATED)
        Order order = orderService.createOrder(testEvent.getId(), "user@example.com", testPrice.getId());
        assertNotNull(order);
        assertEquals(OrderStatus.CREATED, order.getStatus());

        // 2. build mock payment-completed payload
        Map<String, Object> paymentEvent = Map.of(
                "orderId", order.getId(),
                "userEmail", order.getUserEmail(),
                "paymentIntentId", "pi_test_123",
                "amount", testPrice.getAmount(),
                "currency", testPrice.getCurrency(),
                "metadata", Map.of("priceId", testPrice.getId())
        );
        String paymentJson = objectMapper.writeValueAsString(paymentEvent);

        // 3. send payment-completed message
        kafkaTemplate.send(KafkaTopics.PAYMENT_COMPLETED, order.getId(), paymentJson);
        kafkaTemplate.flush();

        // 4. wait a bit for listener processing(in real tests prefer awaitility)
        Awaitility.await()
                .atMost(Duration.ofSeconds(5))
                .untilAsserted(() -> {
                    // 5. assert order was marked PAID
                    Order updatedOrder = orderRepository.findById(order.getId()).orElseThrow();
                    assertEquals(OrderStatus.PAID, updatedOrder.getStatus());
                });

        Order updatedOrder = orderRepository.findById(order.getId()).orElseThrow();
        assertEquals(OrderStatus.PAID, updatedOrder.getStatus());

        // 6. assert ticket exists
        Optional<Ticket> optTicket = ticketRepository.findFirstByOrderIdAndPriceId(order.getId(), testPrice.getId());
        assertTrue(optTicket.isPresent(), "Ticket should be created");
        Ticket ticket = optTicket.get();
        assertEquals(TicketStatus.GENERATED, ticket.getStatus());
        assertNotNull(ticket.getTicketHash(), "Ticket has should be generated");

        // 7. consume ticket_created topic to verify downstream event was emitted
        // user a temporary consumer to read from the topic
        var consumerPros = KafkaTestUtils.consumerProps("test-consumer", "false", embeddedKafka);
        consumerPros.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
        consumerPros.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
        var consumerFactory = new KafkaConsumer<String, String>(consumerPros);
        embeddedKafka.consumeFromEmbeddedTopics(consumerFactory, KafkaTopics.TICKET_CREATED);
        ConsumerRecord<String, String> record = KafkaTestUtils.getSingleRecord(consumerFactory, KafkaTopics.TICKET_CREATED);
        assertNotNull(record, "ticket_created message should be produced");
        JsonNode ticketCreatedPayload = objectMapper.readTree(record.value());
        assertEquals(ticket.getTicketHash(), ticketCreatedPayload.get("ticketHash").asText());
        assertEquals(order.getId(), ticketCreatedPayload.get("orderId").asText());
        assertEquals(testPrice.getId(), ticketCreatedPayload.get("priceId").asText());
        assertEquals(ticket.getStatus().name(), ticketCreatedPayload.get("status").asText());
        assertEquals(order.getUserEmail(), ticketCreatedPayload.get("userEmail").asText());


    }


}
