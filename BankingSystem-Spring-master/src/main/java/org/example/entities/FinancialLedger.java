package org.example.entities;

import org.example.entities.*;
import org.example.enums.*;
import org.example.repositories.LedgerRepository;
import jakarta.persistence.*;
import org.hibernate.annotations.*;
import org.hibernate.generator.EventType;
import org.hibernate.type.SqlTypes;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "financial_ledger", schema = "banking")
public class FinancialLedger {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "entry_id")
    private Long entryId;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "transaction_id", nullable = false, updatable = false, unique = true)
    private Transaction transaction;

    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(name = "type", nullable = false, updatable = false)
    private TransactionType type;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sender_account", updatable = false)
    private Account sender;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "recipient_account", updatable = false)
    private Account recipient;

    @Column(name = "amount", nullable = false, updatable = false)
    private BigDecimal amount;

    @Generated(event = EventType.INSERT)
    @Column(name = "date_time", nullable = false, updatable = false)
    private LocalDateTime dateTime;

    protected FinancialLedger() {}

    public static FinancialLedger newEntry(Transaction tx) {
        FinancialLedger entry = new FinancialLedger();
        entry.transaction = tx;
        entry.type = tx.getType();
        entry.sender = tx.getSender() != null ? tx.getSender() : null;
        entry.recipient = tx.getRecipient() != null ? tx.getRecipient() : null;
        entry.amount = tx.getAmount();
        return entry;
    }

    public Long getEntryId() {
        return entryId;
    }

    public void setEntryId(Long entryId) {
        this.entryId = entryId;
    }

    public Transaction getTransaction() {
        return transaction;
    }

    public void setTransaction(Transaction transaction) {
        this.transaction = transaction;
    }

    public TransactionType getType() {
        return type;
    }

    public void setType(TransactionType type) {
        this.type = type;
    }

    public Account getSender() {
        return sender;
    }

    public void setSender(Account sender) {
        this.sender = sender;
    }

    public Account getRecipient() {
        return recipient;
    }

    public void setRecipient(Account recipient) {
        this.recipient = recipient;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public LocalDateTime getDateTime() {
        return dateTime;
    }

    public void setDateTime(LocalDateTime dateTime) {
        this.dateTime = dateTime;
    }
}
