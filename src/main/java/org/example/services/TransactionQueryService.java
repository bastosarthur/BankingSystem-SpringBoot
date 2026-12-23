package org.example.services;

import org.example.dto.responses.TransactionResponse;
import org.example.enums.TransactionType;
import org.example.exceptions.ResourceNotFoundException;
import org.example.exceptions.TransactionNotFoundException;
import org.example.exceptions.UnauthorizedAccessException;
import org.example.repositories.AccountRepository;
import org.example.repositories.TransactionRepository;
import org.springframework.cglib.core.Local;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class TransactionQueryService {

    private final TransactionRepository txRep;

    public TransactionQueryService(TransactionRepository txRep) {
        this.txRep = txRep;
    }

    public TransactionResponse findTransaction(Long accountNumber, Long transactionId) {

        TransactionResponse response = txRep.findTransactionById(transactionId)
                .orElseThrow(() -> new TransactionNotFoundException("Transaction not found."));

        if (!accountNumber.equals(response.senderAccount()) && !accountNumber.equals(response.recipientAccount())) {
            throw new UnauthorizedAccessException();
        }

        return response;
    }

    public List<TransactionResponse> accountTxHistory(Long accountNumber) {

        return txRep.accountTxHistory(accountNumber);
    }

    public List<TransactionResponse> accountTxByDate(Long accountNumber, LocalDate date) {

        LocalDateTime startOfDay = date.atStartOfDay();
        LocalDateTime startOfNextDay = date.plusDays(1).atStartOfDay();

        return txRep.accountTxByDate(accountNumber, startOfDay, startOfNextDay);
    }

    public List<TransactionResponse> accountTxByType(Long accountNumber, TransactionType type) {

        return txRep.accountTxByType(accountNumber, type);
    }


}
