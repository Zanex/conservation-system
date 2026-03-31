package it.tuadominio.lexkeep.worker.validation;

import eu.europa.esig.dss.enumerations.Indication;
import eu.europa.esig.dss.model.DSSDocument;
import eu.europa.esig.dss.model.FileDocument;
import eu.europa.esig.dss.simplereport.SimpleReport;
import eu.europa.esig.dss.validation.CommonCertificateVerifier;
import eu.europa.esig.dss.validation.SignedDocumentValidator;
import eu.europa.esig.dss.validation.reports.Reports;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.File;

@Service
@Slf4j
public class LegalValidationService {

    public void validateDocument(File file) {
        try {
            DSSDocument document = new FileDocument(file);
            SignedDocumentValidator validator = SignedDocumentValidator.fromDocument(document);

            // Configure certificate verifier if needed
            CommonCertificateVerifier cv = new CommonCertificateVerifier();
            validator.setCertificateVerifier(cv);

            Reports reports = validator.validateDocument();
            SimpleReport simpleReport = reports.getSimpleReport();

            Indication indication = simpleReport.getIndication(simpleReport.getFirstSignatureId());

            if (indication != Indication.TOTAL_PASSED) {
                log.error("Validation failed with indication: {}", indication);
                throw new ValidationException("Document validation failed: " + indication);
            }

            log.info("Document passed eIDAS validation successfully.");

        } catch (ValidationException ve) {
            throw ve;
        } catch (Exception e) {
            log.error("Error during document validation", e);
            throw new ValidationException("Failed to validate document due to an error", e);
        }
    }
}
