package it.tuadominio.lexkeep.worker.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

import java.util.UUID;

@Entity
@Table(name = "conservazione_tasks")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SipTask {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "external_document_id")
    private String externalDocumentId;

    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private SipStatus status;

    @Column(name = "archive_urn")
    private String archiveUrn;

    @Column(name = "error_details")
    private String errorDetails;
}
