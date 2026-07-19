package com.example.producerusers.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Instant;
import java.util.concurrent.CompletableFuture;

import com.example.producerusers.dto.PublishedUserEventResponse;
import com.example.producerusers.event.UserEventFactory;
import com.example.producerusers.exception.GlobalExceptionHandler;
import com.example.producerusers.event.UserEventType;
import com.example.producerusers.service.UserEventProducerService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(UserEventController.class)
@Import({UserEventFactory.class, GlobalExceptionHandler.class})
class UserEventControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UserEventProducerService producerService;

    @Test
    void shouldRejectInvalidCreateRequest() throws Exception {
        mockMvc.perform(post("/api/user-events/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
    }

    @Test
    void shouldReturnAcceptedWhenEventIsPublished() throws Exception {
        when(producerService.publish(any())).thenReturn(CompletableFuture.completedFuture(
                new PublishedUserEventResponse(
                        "evt-1",
                        UserEventType.USER_CREATE_REQUESTED,
                        "users.events",
                        "RSSMRA80A01H501U",
                        "corr-1",
                        Instant.now(),
                        "Evento accettato e pubblicato su Kafka"
                )
        ));

        mockMvc.perform(post("/api/user-events/create")
                        .header("X-Correlation-Id", "corr-1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "codiceFiscale": "RSSMRA80A01H501U",
                                  "nome": "Mario",
                                  "cognome": "Rossi",
                                  "mail": "mario.rossi@example.com",
                                  "indirizzo": "Roma"
                                }
                                """))
                .andExpect(status().isAccepted())
                .andExpect(jsonPath("$.eventId").value("evt-1"))
                .andExpect(jsonPath("$.topic").value("users.events"));
    }
}
