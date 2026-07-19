package com.example.producerusers.controller;

import java.util.concurrent.CompletableFuture;

import com.example.producerusers.dto.CreateUserEventRequest;
import com.example.producerusers.dto.PublishedUserEventResponse;
import com.example.producerusers.dto.UpdateUserEventRequest;
import com.example.producerusers.event.UserEvent;
import com.example.producerusers.event.UserEventFactory;
import com.example.producerusers.observability.CorrelationId;
import com.example.producerusers.service.UserEventProducerService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/user-events")
@Validated
public class UserEventController {

    private final UserEventFactory eventFactory;
    private final UserEventProducerService producerService;

    public UserEventController(UserEventFactory eventFactory, UserEventProducerService producerService) {
        this.eventFactory = eventFactory;
        this.producerService = producerService;
    }

    @PostMapping("/create")
    public CompletableFuture<ResponseEntity<PublishedUserEventResponse>> createRequested(
            @Valid @RequestBody CreateUserEventRequest request) {
        UserEvent event = eventFactory.createRequested(request, CorrelationId.current());
        return producerService.publish(event)
                .thenApply(response -> ResponseEntity.status(HttpStatus.ACCEPTED).body(response));
    }

    @PutMapping("/update/{userId}")
    public CompletableFuture<ResponseEntity<PublishedUserEventResponse>> updateRequested(
            @PathVariable("userId") @Positive Integer userId,
            @Valid @RequestBody UpdateUserEventRequest request) {
        UserEvent event = eventFactory.updateRequested(userId, request, CorrelationId.current());
        return producerService.publish(event)
                .thenApply(response -> ResponseEntity.status(HttpStatus.ACCEPTED).body(response));
    }

    @DeleteMapping("/delete/{userId}")
    public CompletableFuture<ResponseEntity<PublishedUserEventResponse>> deleteRequested(
            @PathVariable("userId") @Positive Integer userId) {
        UserEvent event = eventFactory.deleteRequested(userId, CorrelationId.current());
        return producerService.publish(event)
                .thenApply(response -> ResponseEntity.status(HttpStatus.ACCEPTED).body(response));
    }
}
