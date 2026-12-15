package com.warung.transaction.kafka;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import com.warung.transaction.event.TransactionCompletedEvent;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@RequiredArgsConstructor
public class TransactionEventProducer {

    private static final String TOPIC = "transaction-completed";

    private final KafkaTemplate<String, TransactionCompletedEvent> kafkaTemplate;

    public void publishTransactionCompleted(TransactionCompletedEvent event) {
        kafkaTemplate.send(TOPIC, event.invoiceNo(), event);
        log.info("Event {} dikirim ke Kafka untuk invoice: {}", TOPIC, event.invoiceNo());
    }
}