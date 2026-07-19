package com.example.producerusers.dto;

import java.time.Instant;

import com.example.producerusers.event.UserEventType;

public record PublishedUserEventResponse(
        String eventId,
        UserEventType eventType,
        String topic,
        String key,
        String correlationId,
        Instant acceptedAt,
        String message
) {}
