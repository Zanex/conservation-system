package it.tuadominio.lexkeep.worker.storage;

import io.minio.GetObjectArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.RemoveObjectArgs;
import io.minio.messages.Retention;
import io.minio.messages.RetentionMode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.time.ZonedDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class MinioStorageService {

    private final MinioClient minioClient;

    @Value("${minio.staging-bucket}")
    private String stagingBucket;

    @Value("${minio.vault-bucket}")
    private String vaultBucket;

    public InputStream downloadFromStaging(String trackingId) {
        String objectName = "staging/" + trackingId + ".pdf";
        try {
            log.info("Downloading file {} da MinIO staging", objectName);
            return minioClient.getObject(
                    GetObjectArgs.builder()
                            .bucket(stagingBucket)
                            .object(objectName)
                            .build());
        } catch (Exception e) {
            log.error("Failed to download file {} from staging", objectName, e);
            throw new RuntimeException("Failed to download file from staging: " + objectName, e);
        }
    }

    public String moveToVault(String trackingId, InputStream fileStream) {
        String objectName = "urn:lexkeep:sip:" + trackingId + ".pdf";
        try {
            // Retention COMPLIANCE per 10 anni
            ZonedDateTime retainUntilDate = ZonedDateTime.now().plusYears(10);
            Retention retention = new Retention(RetentionMode.COMPLIANCE, retainUntilDate);

            log.info("Spostamento del file {} in MinIO vault con retention COMPLIANCE fino al {}", objectName,
                    retainUntilDate);

            minioClient.putObject(
                    PutObjectArgs.builder()
                            .bucket(vaultBucket)
                            .object(objectName)
                            .stream(fileStream, -1, 10485760) // Usa partSize 10MB
                            .contentType("application/pdf")
                            .retention(retention)
                            .build());
            log.info("File rilocato con successo nel vault con URN: {}", objectName);
            return objectName;
        } catch (Exception e) {
            log.error("Error moving object {} to vault", objectName, e);
            throw new RuntimeException("Error moving object to vault", e);
        }
    }

    public void deleteFromStaging(String trackingId) {
        String objectName = "staging/" + trackingId + ".pdf";
        try {
            log.info("Pulizia del file {} da staging", objectName);
            minioClient.removeObject(
                    RemoveObjectArgs.builder()
                            .bucket(stagingBucket)
                            .object(objectName)
                            .build());
            log.info("File rimosso correttamente dallo staging");
        } catch (Exception e) {
            log.error("Error deleting object {} from staging", objectName, e);
            // Non blocca tutto se fallisce il cleanup
        }
    }
}
