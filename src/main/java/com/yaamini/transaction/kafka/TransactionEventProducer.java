package com.yaamini.transaction.kafka;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.yaamini.transaction.model.Transaction;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class TransactionEventProducer {

    private static final String TOPIC = "transactions.submitted";
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    public void publishTransactionEvent(Transaction transaction) {
        try {
            String payload = objectMapper.writeValueAsString(transaction);
            kafkaTemplate.send(TOPIC, transaction.getId().toString(), payload)
                .whenComplete((result, ex) -> {
                    if (ex != null) log.error("Publish failed for tx {}: {}", transaction.getId(), ex.getMessage());
                    else log.debug("Published tx {} to partition {}", transaction.getId(),
                            result.getRecordMetadata().partition());
                });
        } catch (Exception e) {
            log.error("Serialization error for tx {}", transaction.getId(), e);
        }
    }
}
