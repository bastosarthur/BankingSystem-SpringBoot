package org.example.repositories;

import org.example.entities.Account;

import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.Lock;
import jakarta.persistence.LockModeType;


@Repository
public interface AccountRepository extends JpaRepository<Account, Long> {

    boolean existsByCpfOrCnpj(String cpf, String cnpj);
    boolean existsByEmailIgnoreCase(String email);
    boolean existsByPhoneIgnoreCase(String phone);
    boolean existsByCreditCard(String number);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT a FROM Account a WHERE a.cpf = :cpf")
    Account findByCpfForUpdate(@Param("cpf") String cpf);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT a FROM Account a WHERE a.cnpj = :cnpj")
    Account findByCnpjForUpdate(@Param("cnpj") String cnpj);
}
