package org.example.entities;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import org.hibernate.annotations.Generated;
import org.hibernate.generator.EventType;

@Entity
@Table(name = "account_credentials", schema = "banking")
public class AccountCredentials {

    @Id
    @Column(name = "account", nullable = false, updatable = false, unique = true)
    private Long customerId;

    @Column(name = "password", nullable = false)
    private String hashedPassword;

    @Generated(event = EventType.INSERT)
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    protected AccountCredentials() {}

    public AccountCredentials(Long customerId, String hashedPassword) {
        this.customerId = customerId;
        this.hashedPassword = hashedPassword;
    }

    public Long getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Long newCustomerId) {
        this.customerId = newCustomerId;
    }

    public String getHashedPassword() {
        return hashedPassword;
    }

    public void setHashedPassword(String newHashedPassword) {
        this.hashedPassword = newHashedPassword;
    }
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime newUpdatedAt) {
        this.updatedAt = newUpdatedAt;
    }
}
