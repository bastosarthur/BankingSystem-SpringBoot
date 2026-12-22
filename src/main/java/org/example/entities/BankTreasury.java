package org.example.entities;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "bank_treasury", schema = "banking")
public class BankTreasury {

    @Id
    @Column(name = "id")
    private Long id = 1L;

    @Column(name = "liquid_reserve", nullable = false, precision = 15, scale = 2)
    private BigDecimal liquidReserve = BigDecimal.ZERO;

    @Column(name = "overnight_investment", nullable = false, precision = 15, scale = 2)
    private BigDecimal overnightInvestment = BigDecimal.ZERO;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt = LocalDateTime.now();

    protected BankTreasury() {
    }

    public BankTreasury(BigDecimal liquidReserve, BigDecimal overnightInvestment) {
        this.id = 1L;
        this.liquidReserve = liquidReserve;
        this.overnightInvestment = overnightInvestment;
        this.updatedAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public BigDecimal getLiquidReserve() {
        return liquidReserve;
    }

    public void setLiquidReserve(BigDecimal liquidReserve) {
        this.liquidReserve = liquidReserve;
        this.updatedAt = LocalDateTime.now();
    }

    public BigDecimal getOvernightInvestment() {
        return overnightInvestment;
    }

    public void setOvernightInvestment(BigDecimal overnightInvestment) {
        this.overnightInvestment = overnightInvestment;
        this.updatedAt = LocalDateTime.now();
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}