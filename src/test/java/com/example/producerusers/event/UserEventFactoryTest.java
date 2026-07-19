package com.example.producerusers.event;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import com.example.producerusers.dto.CreateUserEventRequest;
import org.junit.jupiter.api.Test;

class UserEventFactoryTest {

    @Test
    void shouldCreateUserCreateRequestedEvent() {
        UserEventFactory factory = new UserEventFactory(Clock.fixed(Instant.parse("2026-07-07T10:00:00Z"), ZoneOffset.UTC));

        UserEvent event = factory.createRequested(
                new CreateUserEventRequest(" RSSMRA80A01H501U ", " Mario ", " Rossi ", " mario.rossi@example.com ", " Roma "),
                "corr-1"
        );

        assertThat(event.eventId()).isNotBlank();
        assertThat(event.eventType()).isEqualTo(UserEventType.USER_CREATE_REQUESTED);
        assertThat(event.occurredAt()).isEqualTo(Instant.parse("2026-07-07T10:00:00Z"));
        assertThat(event.correlationId()).isEqualTo("corr-1");
        assertThat(event.source()).isEqualTo("producer-users");
        assertThat(event.payload().codiceFiscale()).isEqualTo("RSSMRA80A01H501U");
        assertThat(event.payload().nome()).isEqualTo("Mario");
    }
}
