package it.tuadominio.lexkeep.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.OffsetDateTime;

public record SincroMetadata(
    @NotBlank
    @JsonProperty("externalDocumentId")
    String externalDocumentId,

    @NotBlank
    @JsonProperty("documentType")
    String documentType,

    @NotBlank
    @JsonProperty("author")
    String author,

    @NotNull
    @JsonProperty("creationDate")
    OffsetDateTime creationDate
) {}
