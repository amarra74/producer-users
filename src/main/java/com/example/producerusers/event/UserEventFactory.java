package com.example.producerusers.event;

import java.time.Clock;
import java.time.Instant;
import java.util.UUID;

import com.example.producerusers.dto.CreateUserEventRequest;
import com.example.producerusers.dto.UpdateUserEventRequest;
import org.springframework.stereotype.Component;

@Component
public class UserEventFactory {

    private static final String SOURCE = "producer-users";

    private final Clock clock;

    public UserEventFactory() {
        this(Clock.systemUTC());
    }

    UserEventFactory(Clock clock) {
        this.clock = clock;
    }

    public UserEvent createRequested(CreateUserEventRequest request, String correlationId) {
        return new UserEvent(
                UUID.randomUUID().toString(),
                UserEventType.USER_CREATE_REQUESTED,
                Instant.now(clock),
                correlationId,
                SOURCE,
                new UserPayload(
                        null,
                        trim(request.codiceFiscale()),
                        trim(request.nome()),
                        trim(request.cognome()),
                        trim(request.mail()),
                        trim(request.indirizzo())
                )
        );
    }

    public UserEvent updateRequested(Integer userId, UpdateUserEventRequest request, String correlationId) {
        return new UserEvent(
                UUID.randomUUID().toString(),
                UserEventType.USER_UPDATE_REQUESTED,
                Instant.now(clock),
                correlationId,
                SOURCE,
                new UserPayload(
                        userId,
                        trim(request.codiceFiscale()),
                        trim(request.nome()),
                        trim(request.cognome()),
                        trim(request.mail()),
                        trim(request.indirizzo())
                )
        );
    }

    public UserEvent deleteRequested(Integer userId, String correlationId) {
        return new UserEvent(
                UUID.randomUUID().toString(),
                UserEventType.USER_DELETE_REQUESTED,
                Instant.now(clock),
                correlationId,
                SOURCE,
                new UserPayload(userId, null, null, null, null, null)
        );
    }

    private String trim(String value) {
        return value == null ? null : value.trim();
    }
}
