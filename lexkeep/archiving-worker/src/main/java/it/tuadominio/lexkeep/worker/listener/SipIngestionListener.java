package it.tuadominio.lexkeep.worker.listener;

import it.tuadominio.lexkeep.worker.service.ArchivingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
public class SipIngestionListener {

    private final ArchivingService archivingService;

    @KafkaListener(topics = "sip-received", groupId = "archiving-group")
    public void onSipReceived(@Payload String trackingIdStr) {
        UUID trackingId = UUID.fromString(trackingIdStr);
        log.info("Received Kafka message to archive SIP with trackingId: {}", trackingId);
        archivingService.processAndArchive(trackingId);
    }
}
