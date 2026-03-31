package it.tuadominio.lexkeep.worker.service;

import it.tuadominio.lexkeep.worker.entity.SipStatus;
import it.tuadominio.lexkeep.worker.entity.SipTask;
import it.tuadominio.lexkeep.worker.repository.SipTaskRepository;
import it.tuadominio.lexkeep.worker.storage.MinioStorageService;
import it.tuadominio.lexkeep.worker.validation.LegalValidationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class ArchivingService {

    private final SipTaskRepository sipTaskRepository;
    private final MinioStorageService minioStorageService;
    private final LegalValidationService legalValidationService;

    @Transactional
    public void processAndArchive(UUID trackingId) {
        log.info("Starting processing for trackingId: {}", trackingId);

        // 1. Retrieve SipTask (throw if missing)
        SipTask sipTask = sipTaskRepository.findById(trackingId)
                .orElseThrow(() -> new IllegalArgumentException("SipTask not found for id: " + trackingId));

        // 2. Update status to VALIDATING
        sipTask.setStatus(SipStatus.VALIDATING);
        sipTaskRepository.save(sipTask);
        log.info("Status updated to VALIDATING for trackingId: {}", trackingId);

        // 3. Download from MinIO Staging and save to local temp file
        File tempFile = null;
        try {
            tempFile = File.createTempFile("sip-staging-", ".pdf");
            try (InputStream in = minioStorageService.downloadFromStaging(trackingId.toString());
                 FileOutputStream out = new FileOutputStream(tempFile)) {
                in.transferTo(out);
            }
        } catch (Exception e) {
            throw new RuntimeException("Error downloading from staging to local temp file", e);
        }

        try {
            // 4. Validate file
            log.info("Starting eIDAS validation for file: {}", tempFile.getName());
            legalValidationService.validateDocument(tempFile);

            // 5. If valid, send to Minio vault
            String archiveUrn;
            try (FileInputStream fis = new FileInputStream(tempFile)) {
                archiveUrn = minioStorageService.moveToVault(trackingId.toString(), fis);
            } catch (Exception e) {
                throw new RuntimeException("Error uploading file to MinIO vault", e);
            }

            // 6. Update DB with status CONSERVED and MinIO URN
            sipTask.setStatus(SipStatus.CONSERVED);
            sipTask.setArchiveUrn(archiveUrn);
            sipTaskRepository.save(sipTask);

            // 7. Cleanup staging
            minioStorageService.deleteFromStaging(trackingId.toString());
            log.info("Archiving completed successfully for trackingId: {}", trackingId);

        } finally {
            if (tempFile != null && tempFile.exists()) {
                tempFile.delete();
            }
        }
        
        log.info("Archiving completed successfully for trackingId: {}", trackingId);
    }
}
