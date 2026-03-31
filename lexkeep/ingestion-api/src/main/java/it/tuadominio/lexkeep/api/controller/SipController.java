package it.tuadominio.lexkeep.api.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import it.tuadominio.lexkeep.api.service.IngestionService;
import it.tuadominio.lexkeep.dto.AsyncResponse;
import it.tuadominio.lexkeep.dto.SincroMetadata;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;

import java.util.Set;

@RestController
@RequestMapping("/api/v1/sip")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Versamento", description = "Endpoint per la presa in carico dei documenti")
public class SipController {

    private final IngestionService ingestionService;
    private final ObjectMapper objectMapper;
    private final Validator validator;

    @Operation(summary = "Versa un nuovo documento SIP", description = "Accetta un file e i metadati SInCRO. Restituisce un Tracking ID asincrono.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "202", description = "Presa in carico completata (Pending)"),
            @ApiResponse(responseCode = "400", description = "Metadati non validi o file mancante"),
            @ApiResponse(responseCode = "401", description = "Token JWT mancante o non valido"),
            @ApiResponse(responseCode = "403", description = "Permessi insufficienti (manca lo scope versamento)")
    })
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<AsyncResponse> uploadSip(
            @Parameter(description = "File PDF max 50MB") @RequestPart("document") MultipartFile document,
            @Parameter(description = "JSON con metadati SInCRO") @RequestPart("metadata") String metadataJson) {

        try {
            // 1. Deserializzazione del JSON
            SincroMetadata metadata = objectMapper.readValue(metadataJson, SincroMetadata.class);

            // 2. Validazione manuale del record
            Set<ConstraintViolation<SincroMetadata>> violations = validator.validate(metadata);
            if (!violations.isEmpty()) {
                return ResponseEntity.badRequest().body(new AsyncResponse(null, "REJECTED", "Metadati non validi: controlla i campi obbligatori."));
            }

            // 3. Delega della logica di business al Service
            AsyncResponse response = ingestionService.processIncomingSip(document, metadata);

            // 4. Risposta asincrona 202 Accepted
            return ResponseEntity.status(HttpStatus.ACCEPTED).body(response);
        } catch (JsonProcessingException e) {
            log.error("Failed to parse metadata", e);
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid metadata format", e);
        }
    }
}
