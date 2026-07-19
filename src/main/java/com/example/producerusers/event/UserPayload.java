package com.example.producerusers.event;

public record UserPayload(
        Integer userId,
        String codiceFiscale,
        String nome,
        String cognome,
        String mail,
        String indirizzo
) {}
