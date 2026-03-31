package it.tuadominio.lexkeep.api.repository;

import it.tuadominio.lexkeep.api.entity.SipTask;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface SipTaskRepository extends JpaRepository<SipTask, UUID> {
}
