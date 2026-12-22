package org.example.services;

import org.example.enums.*;
import org.example.exceptions.InvalidInvestmentAmountException;
import org.example.repositories.*;
import org.example.entities.*;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
public class BankTreasuryService {

    private final BankTreasuryRepository bankRep;
    private final TransactionRepository transactionRep;
    private final AuditLogsRepository logRep;
    private final LedgerRepository ledgerRep;
    private final AccountRepository accountRep;


    public BankTreasuryService(BankTreasuryRepository bankRep, TransactionRepository transactionRep,
                               AuditLogsRepository logRep, LedgerRepository ledgerRep, AccountRepository accountRep) {
        this.bankRep = bankRep;
        this.transactionRep = transactionRep;
        this.logRep = logRep;
        this.ledgerRep = ledgerRep;
        this.accountRep = accountRep;

    }

    private final BigDecimal liquidReservePercentage = BigDecimal.valueOf(0.30);
    private final Long investmentAccountNumber = 6000L;
    private final Long revenueAccountNumber = 5000L;
    private final BigDecimal overNightProfit = BigDecimal.valueOf(0.000508);

    @Scheduled(cron = "${treasury.sweep.cron}", zone = "America/Recife")
    @Transactional
    public void dailyRebalanceAndInvestment() {

        BigDecimal dailyAssets = bankRep.dailyBalanceSum();
        BankTreasury treasury = bankRep.findByIdForUpdate();
        treasury.setLiquidReserve
                (dailyAssets.multiply(liquidReservePercentage).setScale(2, RoundingMode.HALF_UP));
        treasury.setOvernightInvestment
                (dailyAssets.subtract(treasury.getLiquidReserve()).setScale(2, RoundingMode.HALF_UP));
        if (treasury.getOvernightInvestment().compareTo(BigDecimal.valueOf(1000)) <= 0) {
            throw new InvalidInvestmentAmountException();
        }
        Account externalInvestmentAccount = accountRep.findByIdForUpdate(investmentAccountNumber)
                .orElse(null);
        externalInvestmentAccount.setBalance(treasury.getOvernightInvestment());
        Transaction transaction = new Transaction(
                TransactionType.OVERNIGHT_INVESTMENT, null, externalInvestmentAccount,
                treasury.getOvernightInvestment(), TransactionStatus.APPROVED);
        transactionRep.save(transaction);
        ledgerRep.save(FinancialLedger.newEntry(transaction));
        logRep.save(AuditLogs.success(transaction, null, null));
    }

    @Scheduled(cron = "${treasury.return.cron}", zone = "America/Recife")
    @Transactional
    public void dailyInvestmentProfit() {

        Account externalInvestmentAccount = accountRep.findByIdForUpdate(investmentAccountNumber)
                .orElse(null);
        BigDecimal investmentPrincipal = externalInvestmentAccount.getBalance();
        if (investmentPrincipal.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidInvestmentAmountException();
        }
        BigDecimal profit = investmentPrincipal.multiply(
                overNightProfit).setScale(2, RoundingMode.HALF_UP);
        externalInvestmentAccount.setBalance
                (investmentPrincipal.add(profit).setScale(2, RoundingMode.HALF_UP));

        transactionRep.save(new Transaction(TransactionType.INVESTMENT_PROFIT_SIMULATOR, externalInvestmentAccount,
                externalInvestmentAccount, profit, TransactionStatus.APPROVED));
        Account revenueAccount = accountRep.findByIdForUpdate(revenueAccountNumber)
                .orElse(null);
        externalInvestmentAccount.setBalance(investmentPrincipal);
        revenueAccount.setBalance(revenueAccount.getBalance().add(
                profit).setScale(2, RoundingMode.HALF_UP));
        Transaction transaction = new Transaction(TransactionType.OVERNIGHT_PROFIT, externalInvestmentAccount,
                revenueAccount, profit, TransactionStatus.APPROVED);
        transactionRep.save(transaction);
        logRep.save(AuditLogs.success(transaction, null, null));
        ledgerRep.save(FinancialLedger.newEntry(transaction));
        externalInvestmentAccount.setBalance(BigDecimal.ZERO);
        BankTreasury treasury = bankRep.findByIdForUpdate();
        treasury.setOvernightInvestment(BigDecimal.ZERO);
        treasury.setLiquidReserve(
                treasury.getLiquidReserve().add(investmentPrincipal).setScale(2, RoundingMode.HALF_UP));
        Transaction principalRedemption = new Transaction(
                TransactionType.OVERNIGHT_REDEMPTION, externalInvestmentAccount, null,
                investmentPrincipal, TransactionStatus.APPROVED);
        transactionRep.save(principalRedemption);
        logRep.save(AuditLogs.success(principalRedemption, null, null));
        ledgerRep.save(FinancialLedger.newEntry(principalRedemption));

    }
}
