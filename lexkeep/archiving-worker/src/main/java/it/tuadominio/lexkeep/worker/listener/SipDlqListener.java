package it.tuadominio.lexkeep.worker.listener;

import it.tuadominio.lexkeep.worker.entity.SipStatus;
import it.tuadominio.lexkeep.worker.repository.SipTaskRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
public class SipDlqListener {

    private final SipTaskRepository sipTaskRepository;

    @KafkaListener(topics = "sip-received.DLT", groupId = "archiving-dlq-group")
    public void onSipDlq(
            @Payload String trackingIdStr,
            @Header(name = KafkaHeaders.EXCEPTION_MESSAGE, required = false) String exceptionMessage) {

        try {
            UUID trackingId = UUID.fromString(trackingIdStr);
            log.warn("Processing DLQ message for trackingId: {} with error: {}", trackingId, exceptionMessage);

            sipTaskRepository.findById(trackingId).ifPresent(task -> {
                task.setStatus(SipStatus.FAILED);
                task.setErrorDetails(exceptionMessage != null ? exceptionMessage : "Unknown error in Kafka DLQ");
                sipTaskRepository.save(task);
                log.info("Marked SipTask {} as FAILED", trackingId);
            });
        } catch (Exception e) {
            log.error("Failed to process DLQ message", e);
        }
    }
}
