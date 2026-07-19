package com.example.producerusers.service;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.concurrent.CompletableFuture;

import com.example.producerusers.dto.PublishedUserEventResponse;
import com.example.producerusers.event.UserEvent;
import com.example.producerusers.event.UserEventType;
import com.example.producerusers.observability.CorrelationId;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Service;

@Service
public class UserEventProducerService {

    private static final Logger log = LoggerFactory.getLogger(UserEventProducerService.class);

    private final KafkaTemplate<String, UserEvent> kafkaTemplate;
    private final String topic;

    public UserEventProducerService(KafkaTemplate<String, UserEvent> kafkaTemplate,
                                    @Value("${app.kafka.topics.user-events}") String topic) {
        this.kafkaTemplate = kafkaTemplate;
        this.topic = topic;
    }

    public CompletableFuture<PublishedUserEventResponse> publish(UserEvent event) {
        String key = resolveKey(event);
        ProducerRecord<String, UserEvent> record = new ProducerRecord<>(topic, key, event);
        if (event.correlationId() != null && !event.correlationId().isBlank()) {
            record.headers().add(CorrelationId.HEADER_NAME, event.correlationId().getBytes(StandardCharsets.UTF_8));
        }
        record.headers().add("eventId", event.eventId().getBytes(StandardCharsets.UTF_8));
        record.headers().add("eventType", event.eventType().name().getBytes(StandardCharsets.UTF_8));

        return kafkaTemplate.send(record)
                .thenApply(result -> toResponse(event, key, result))
                .whenComplete((response, error) -> {
                    if (error != null) {
                        log.error("Kafka user event publish failed. eventId={}, type={}, key={}", event.eventId(), event.eventType(), key, error);
                    }
                });
    }

    private PublishedUserEventResponse toResponse(UserEvent event, String key, SendResult<String, UserEvent> result) {
        log.info("Kafka user event published. eventId={}, type={}, topic={}, partition={}, offset={}, key={}",
                event.eventId(),
                event.eventType(),
                result.getRecordMetadata().topic(),
                result.getRecordMetadata().partition(),
                result.getRecordMetadata().offset(),
                key);
        return new PublishedUserEventResponse(
                event.eventId(),
                event.eventType(),
                result.getRecordMetadata().topic(),
                key,
                event.correlationId(),
                Instant.now(),
                "Evento accettato e pubblicato su Kafka"
        );
    }

    private String resolveKey(UserEvent event) {
        if (event.payload() == null) {
            return event.eventId();
        }
        if (event.eventType() == UserEventType.USER_CREATE_REQUESTED && event.payload().codiceFiscale() != null) {
            return event.payload().codiceFiscale().trim().toUpperCase();
        }
        if (event.payload().userId() != null) {
            return String.valueOf(event.payload().userId());
        }
        return event.eventId();
    }
}
