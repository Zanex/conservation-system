package it.tuadominio.lexkeep.worker.repository;

import it.tuadominio.lexkeep.worker.entity.SipTask;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface SipTaskRepository extends JpaRepository<SipTask, UUID> {
    Optional<SipTask> findByExternalDocumentId(String externalDocumentId);
}
