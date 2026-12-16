package org.example.repositories;

import org.example.entities.AuditLogs;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

public interface AuditLogsRepository extends JpaRepository<AuditLogs, Long> {
}
