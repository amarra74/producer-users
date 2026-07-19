package com.example.producerusers.event;

import java.time.Instant;

public record UserEvent(
        String eventId,
        UserEventType eventType,
        Instant occurredAt,
        String correlationId,
        String source,
        UserPayload payload
) {}
