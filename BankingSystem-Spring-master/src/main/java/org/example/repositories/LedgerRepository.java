package org.example.repositories;

import org.example.entities.FinancialLedger;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface LedgerRepository extends JpaRepository<FinancialLedger, Long> {
}
