package org.example.repositories;

import org.example.entities.BankTreasury;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;


import java.math.BigDecimal;

@Repository
public interface BankTreasuryRepository extends JpaRepository<BankTreasury, Long> {


    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT b FROM BankTreasury b WHERE b.id = 1L")
    BankTreasury findByIdForUpdate();


    @Query("SELECT COALESCE(SUM(a.balance), 0) FROM Account a WHERE a.type IN ('PERSON', 'BUSINESS')")
    BigDecimal dailyBalanceSum();




}
