package org.example.repositories;

import jakarta.persistence.LockModeType;
import org.example.entities.PaymentRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface PaymentRequestRepository extends JpaRepository<PaymentRequest, Long> {

    boolean existsByExternalReference(@Param("externalReference") UUID reference);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT r FROM PaymentRequest r WHERE r.paymentCode = :code")
    Optional<PaymentRequest> findByPaymentCodeForUpdate(@Param("code") String code);

    @Query("""
            SELECT r
            FROM PaymentRequest r
            WHERE (r.transaction.id = :transactionId
            AND r.status = 'PENDING')
            """)
    List<PaymentRequest> findPendingByTransactionId(@Param("transactionId") Long transactionId);
}
