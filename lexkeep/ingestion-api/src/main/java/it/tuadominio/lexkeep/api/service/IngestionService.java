package it.tuadominio.lexkeep.api.service;

import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.BucketExistsArgs;
import io.minio.MakeBucketArgs;
import org.springframework.beans.factory.annotation.Value;
import it.tuadominio.lexkeep.api.entity.SipStatus;
import it.tuadominio.lexkeep.api.entity.SipTask;
import it.tuadominio.lexkeep.api.repository.SipTaskRepository;
import it.tuadominio.lexkeep.dto.AsyncResponse;
import it.tuadominio.lexkeep.dto.SincroMetadata;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class IngestionService {

    private final SipTaskRepository sipTaskRepository;
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final MinioClient minioClient;

    @Value("${minio.staging-bucket}")
    private String stagingBucket;

    @Transactional
    public AsyncResponse processIncomingSip(MultipartFile document, SincroMetadata metadata) {
        UUID trackingId = UUID.randomUUID();
        
        try {
            // Assicura l'esistenza del bucket
            boolean found = minioClient.bucketExists(
                BucketExistsArgs.builder().bucket(stagingBucket).build()
            );
            if (!found) {
                minioClient.makeBucket(
                    MakeBucketArgs.builder().bucket(stagingBucket).build()
                );
            }

            // Upload su MinIO
            String objectName = trackingId.toString() + "_" + document.getOriginalFilename();
            minioClient.putObject(
                PutObjectArgs.builder()
                    .bucket(stagingBucket)
                    .object(objectName)
                    .stream(document.getInputStream(), document.getSize(), -1)
                    .contentType(document.getContentType())
                    .build()
            );
            log.info("Saved file {} to MinIO staging bucket {}", objectName, stagingBucket);
        } catch (Exception e) {
            log.error("Failed to save file to MinIO", e);
            throw new RuntimeException("Could not store file", e);
        }

        SipTask task = SipTask.builder()
                .trackingId(trackingId)
                .externalDocumentId(metadata.externalDocumentId())
                .status(SipStatus.PENDING)
                .build();
        sipTaskRepository.save(task);

        kafkaTemplate.send("sip-received", trackingId.toString(), trackingId.toString());
        log.info("Published sip-received event for trackingId {}", trackingId);

        return new AsyncResponse(trackingId, "PENDING", "SIP processing started successfully");
    }
}
