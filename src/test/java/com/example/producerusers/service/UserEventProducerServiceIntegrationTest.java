package com.example.producerusers.service;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;

import com.example.producerusers.dto.PublishedUserEventResponse;
import com.example.producerusers.event.UserEvent;
import com.example.producerusers.event.UserEventType;
import com.example.producerusers.event.UserPayload;
import org.apache.kafka.clients.consumer.Consumer;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
import org.springframework.kafka.support.serializer.JsonDeserializer;
import org.springframework.kafka.test.EmbeddedKafkaBroker;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.kafka.test.utils.KafkaTestUtils;
import org.springframework.test.annotation.DirtiesContext;

@SpringBootTest(properties = {
        "spring.kafka.bootstrap-servers=${spring.embedded.kafka.brokers}",
        "app.kafka.topics.user-events=users.events",
        "app.kafka.partitions=3",
        "app.kafka.replicas=1"
})
@EmbeddedKafka(partitions = 3, topics = "users.events")
@DirtiesContext
class UserEventProducerServiceIntegrationTest {

    @Autowired
    private UserEventProducerService service;

    @Autowired
    private EmbeddedKafkaBroker embeddedKafkaBroker;

    @Test
    void shouldPublishUserEventToKafka() throws Exception {
        UserEvent event = new UserEvent(
                "evt-it-1",
                UserEventType.USER_CREATE_REQUESTED,
                Instant.parse("2026-07-07T10:00:00Z"),
                "corr-it-1",
                "producer-users",
                new UserPayload(null, "RSSMRA80A01H501U", "Mario", "Rossi", "mario.rossi@example.com", "Roma")
        );

        PublishedUserEventResponse response = service.publish(event).get();

        assertThat(response.eventId()).isEqualTo("evt-it-1");
        assertThat(response.topic()).isEqualTo("users.events");
        assertThat(response.key()).isEqualTo("RSSMRA80A01H501U");

        Map<String, Object> consumerProps = KafkaTestUtils.consumerProps("producer-users-it", "false", embeddedKafkaBroker);
        JsonDeserializer<UserEvent> valueDeserializer = new JsonDeserializer<>(UserEvent.class, false);
        valueDeserializer.addTrustedPackages("com.example.producerusers.event");

        try (Consumer<String, UserEvent> consumer = new DefaultKafkaConsumerFactory<>(
                consumerProps,
                new StringDeserializer(),
                valueDeserializer
        ).createConsumer()) {
            embeddedKafkaBroker.consumeFromAnEmbeddedTopic(consumer, "users.events");
            ConsumerRecord<String, UserEvent> record = KafkaTestUtils.getSingleRecord(consumer, "users.events", Duration.ofSeconds(10));
            assertThat(record.key()).isEqualTo("RSSMRA80A01H501U");
            assertThat(record.value().eventId()).isEqualTo("evt-it-1");
            assertThat(record.value().eventType()).isEqualTo(UserEventType.USER_CREATE_REQUESTED);
        }
    }
}
