package com.qingfan.ticketingservice.config;

import org.apache.kafka.common.TopicPartition;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.core.ConsumerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.kafka.support.ExponentialBackOffWithMaxRetries;
import org.springframework.kafka.support.serializer.DeserializationException;

import java.util.concurrent.TimeUnit;

@Configuration
public class KafkaListenerConfig {

    private static final Logger log = LoggerFactory.getLogger(KafkaListenerConfig.class);

    public ConcurrentKafkaListenerContainerFactory<String, String> kafkaListenerContainerFactory(
            ConsumerFactory<String, String> consumerFactory,
            KafkaTemplate<String, String> kafkaTemplate) {
        ConcurrentKafkaListenerContainerFactory<String, String> factory = new ConcurrentKafkaListenerContainerFactory<>();
        factory.setConsumerFactory(consumerFactory);

        // dead-letter: send failed message to other topic
        DeadLetterPublishingRecoverer recoverer = new DeadLetterPublishingRecoverer(kafkaTemplate,
                (record, ex) -> {
                    // define topic
                    String dlqTopic = record.topic() + ".DLT";
                    return new TopicPartition(dlqTopic, record.partition());
                });

        // backoff
        ExponentialBackOffWithMaxRetries backOff = new ExponentialBackOffWithMaxRetries(3); // retry 3 times and then recoverer
        backOff.setInitialInterval(TimeUnit.SECONDS.toMillis(1)); // 1s
        backOff.setMultiplier(2.0);
        backOff.setMaxInterval(TimeUnit.SECONDS.toMillis(8)); // up 8s

        DefaultErrorHandler errorHandler = new DefaultErrorHandler(recoverer, backOff);

        errorHandler.addNotRetryableExceptions(DeserializationException.class);

        errorHandler.setRetryListeners((record, ex, attempt) -> {
            log.warn("Retrying (attempt={}) for record key={} topic={} due to {}",
                    attempt, record.key(), record.topic(), ex.getMessage());
        });

        factory.setCommonErrorHandler(errorHandler);

        return factory;

    }

}
