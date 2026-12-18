package org.example.repositories;

import org.example.entities.PaymentRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.UUID;

@Repository
public interface PaymentRequestRepository extends JpaRepository<PaymentRequest, Long> {

    boolean existsByExternalReference(@Param("externalReference") UUID reference);
}
