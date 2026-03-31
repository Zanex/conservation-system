package it.tuadominio.lexkeep.dto;

import java.time.Instant;
import java.util.UUID;

public record SipEvent(
    UUID trackingId,
    Instant timestamp,
    String eventType
) {}
