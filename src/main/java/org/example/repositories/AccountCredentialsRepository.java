package org.example.repositories;

import org.example.entities.AccountCredentials;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AccountCredentialsRepository extends JpaRepository<AccountCredentials, Long> {
}
