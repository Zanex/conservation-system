package it.tuadominio.lexkeep.dto;

import java.util.UUID;

public record AsyncResponse(
    UUID trackingId,
    String status,
    String message
) {}
