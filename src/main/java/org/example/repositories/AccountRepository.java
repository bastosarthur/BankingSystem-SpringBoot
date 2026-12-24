package org.example.repositories;

import org.example.dto.responses.BalanceResponse;
import org.example.entities.Account;

import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.Lock;
import jakarta.persistence.LockModeType;

import java.util.Optional;


@Repository
public interface AccountRepository extends JpaRepository<Account, Long> {

    boolean existsByCpfOrCnpj(String cpf, String cnpj);
    boolean existsByEmailIgnoreCase(String email);
    boolean existsByPhoneIgnoreCase(String phone);
    boolean existsByCardNumber(String number);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT a FROM Account a WHERE a.cpf = :document OR a.cnpj = :document")
    Optional<Account> findByCpfOrCnpjForUpdate(@Param("document") String document);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT a FROM Account a WHERE a.accountNumber = :accountNumber")
    Optional<Account> findByIdForUpdate(@Param("accountNumber") Long accountNumber);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT a FROM Account a
            WHERE a.email = :recipient
            OR a.phone = :recipient
            """)
    Optional<Account> findByEmailOrPhoneForUpdate(@Param("recipient") String recipient);

    @Query("SELECT a FROM Account a WHERE a.cpf = :document OR a.cnpj = :document")
    Optional<Account> findByCpfOrCnpj(@Param("document") String document);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT a FROM Account a
            WHERE a.cardNumber = :number
            """)
    Optional<Account> findByCardNumberForUpdate(@Param("number") String number);

    @Query("""
            SELECT new org.example.dto.responses.BalanceResponse(
                        a.balance)
            FROM Account a
            WHERE a.accountNumber = :accountNumber
            """)
    Optional<BalanceResponse> accountBalance(@Param("accountNumber") Long accountNumber);
    
    


}
